package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.CopyObjectRequest;
import com.aliyun.oss.model.CopyObjectResult;
import com.aliyun.oss.model.DeleteObjectsRequest;
import com.aliyun.oss.model.DeleteObjectsResult;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.piliofpala.craftstudio.shared.domain.base.exception.ServiceException;
import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config.AliCloudConfig;
import com.piliofpala.craftstudio.shared.infra.cloud.storage.IStorageService;
import com.piliofpala.craftstudio.shared.infra.cloud.storage.dto.ObjectUploadResult;
import com.piliofpala.craftstudio.shared.infra.exception.CloudServiceException;
import com.piliofpala.craftstudio.shared.infra.media.MimeType;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class AliCloudOssService implements IStorageService {
    private final Map<String, String> ossPubKeyCache = new ConcurrentHashMap<>();

    @Resource
    private AliCloudConfig aliCloudConfig;
    @Override
    public ObjectUploadResult handleCallback(String uri, String queryString, String callbackAuthorization, String callbackPubKeyUrl, String callbackBody) {
        boolean ret = false;
        try {
            ret = verifyOSSCallbackRequest(uri, queryString, callbackAuthorization, callbackPubKeyUrl, callbackBody);
            if (ret) {
                String decodedCallbackBody = URLDecoder.decode(callbackBody, StandardCharsets.UTF_8);
                log.info("oss.callback decodedCallbackBody:{}", decodedCallbackBody);
                JsonObject jsonObject = JsonParser.parseString (decodedCallbackBody).getAsJsonObject();
                String fileName = jsonObject.get("fname").getAsString();
                long fileSize = jsonObject.get("size").getAsLong();
                String mimeType = jsonObject.get("mimeType").getAsString();
                var result =  ObjectUploadResult.success(fileName, fileSize, mimeType, extractCustomValues(jsonObject));
                if(MimeType.create(mimeType).isImage()){
                    try{
                        int width = jsonObject.has("width") ? jsonObject.get("width").getAsInt() : 0;
                        int height = jsonObject.has("height") ? jsonObject.get("height").getAsInt() : 0;
                        result.setWidth(width);
                        result.setHeight(height);
                    }catch (NumberFormatException e){
                        log.error("图片无宽高信息");
                    }
                }
                return result;
            } else {
                return ObjectUploadResult.fail();
            }
        } catch (Exception e) {
            log.error("handleCallback error callbackBody:{}", callbackBody);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteObject(String objectName) {
        var ossClient = createOSSClient();
        try {
            // 删除文件或目录。如果要删除目录，目录必须为空。
            ossClient.deleteObject(aliCloudConfig.getOss().getRawBucket(), objectName);
        } catch (OSSException oe) {
            logOssError(oe);
            throw new CloudServiceException("服务异常");
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public Set<String> batchDeleteObjects(Set<String> objectNames) {
        if(objectNames.isEmpty()) {
            log.info("batchDeleteObjects, objectNames is empty");
            return Set.of();
        }
        var ossClient = createOSSClient();
        try {
            String bucketName = aliCloudConfig.getOss().getRawBucket();
            log.info("===============batchDeleteObjects, size:{}==================",objectNames.size());
            objectNames.forEach(log::info);
            DeleteObjectsResult deleteObjectsResult = ossClient.deleteObjects(
                    new DeleteObjectsRequest(bucketName).withKeys(objectNames.stream().toList()).withEncodingType("url")
            );
            List<String> deletedObjects = deleteObjectsResult.getDeletedObjects();
            Set<String> successDeletedObjects = new HashSet<>();
            for(String obj : deletedObjects) {
                String deleteObj =  URLDecoder.decode(obj, "UTF-8");
                log.info("delete object:{}", deleteObj);
                successDeletedObjects.add(deleteObj);
            }
            return successDeletedObjects;

        } catch (OSSException oe) {
            logOssError(oe);
            throw new CloudServiceException("服务异常");
        } catch (UnsupportedEncodingException e){
            log.error(e.getMessage());
            throw new CloudServiceException("服务异常");
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public String obtainObjectNameByUrl(String objectUrl) {
        if(objectUrl==null){
            throw new CloudServiceException("文件url不能为空！");
        }
        try {
            URI uri = new URI(objectUrl);
            String path = uri.getPath();
            // 去掉开头的斜杠
            if (path != null && path.startsWith("/")) {
                path = path.substring(1);
            }
            return path;
        } catch (URISyntaxException e) {
            throw new CloudServiceException("文件url格式错误");
        }
    }

    @Override
    public String buildObjectUrl(String objectName) {
        return String.format("https://%s.%s/%s", aliCloudConfig.getOss().getRawBucket(), aliCloudConfig.getOss().getEndpoint(), objectName);
    }

    @Override
    public void copy(String sourceBucket, String sourceObject, String destinationBucket, String destinationObject) {
        var ossClient = createOSSClient();
        try {
            CopyObjectRequest copyObjectRequest = new CopyObjectRequest(sourceBucket, sourceObject, destinationBucket, destinationObject);
            CopyObjectResult result = ossClient.copyObject(copyObjectRequest);
            log.info("ETag: " + result.getETag() + " LastModified: " + result.getLastModified());
            if(!result.getResponse().isSuccessful()){
                throw new ServiceException("oss错误，请稍后重试");
            }
        }catch (OSSException oe) {
            logOssError(oe);
            throw new ServiceException("oss错误，请稍后重试");
        } catch (ClientException ce) {
            log.error("Caught an ClientException, which means the client encountered "
                    + "a serious internal problem while trying to communicate with OSS, "
                    + "such as not being able to access the network.");
            log.error("Error Message:" + ce.getMessage());
            throw new ServiceException("oss错误，请稍后重试");
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }


    private boolean verifyOSSCallbackRequest(String uri, String queryString, String callbackAuthorization, String callbackPubKeyUrl, String callbackBody) throws NumberFormatException, IOException {
        byte[] pubKey = BinaryUtil.fromBase64String(callbackPubKeyUrl);
        String pubKeyAddr = new String(pubKey);
        if (!pubKeyAddr.startsWith("http://gosspublic.alicdn.com/") && !pubKeyAddr.startsWith("https://gosspublic.alicdn.com/")) {
            log.error("pub key addr must be oss address");
            return false;
        } else {
            String decodeUri = URLDecoder.decode(uri, "UTF-8");
            String authStr = decodeUri;
            if (queryString != null && !queryString.equals("")) {
                authStr = decodeUri + "?" + queryString;
            }

            authStr = authStr + "\n" + callbackBody;
            byte[] authorization = BinaryUtil.fromBase64String(callbackAuthorization);
            String publicKey = this.getPubKey(pubKeyAddr);
            if (publicKey == null || publicKey.isBlank()) {
                log.error("fetch oss callback public key failed, pubKeyAddr={}", pubKeyAddr);
                return false;
            }
            return this.doCheck(authStr, authorization, publicKey);
        }
    }

    private String getPubKey(String url) {
        String cachedPubKey = ossPubKeyCache.get(url);
        if (cachedPubKey != null && !cachedPubKey.isBlank()) {
            return cachedPubKey;
        }

        BufferedReader in = null;
        String content = null;

        try {
            DefaultHttpClient client = new DefaultHttpClient();
            HttpGet request = new HttpGet();
            request.setURI(new URI(url));
            HttpResponse response = client.execute(request);
            in = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
            StringBuffer sb = new StringBuffer("");
            String line = "";
            String NL = System.getProperty("line.separator");

            while((line = in.readLine()) != null) {
                sb.append(line + NL);
            }

            in.close();
            content = sb.toString();
            if (content != null && !content.isBlank()) {
                ossPubKeyCache.put(url, content);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception e) {
                    log.error(e.getMessage());
                }
            }

            return content;
        }
    }

    private boolean doCheck(String content, byte[] sign, String publicKey) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            publicKey = publicKey.replace("-----BEGIN PUBLIC KEY-----", "");
            publicKey = publicKey.replace("-----END PUBLIC KEY-----", "");
            byte[] encodedKey = BinaryUtil.fromBase64String(publicKey);
            PublicKey pubKey = keyFactory.generatePublic(new X509EncodedKeySpec(encodedKey));
            Signature signature = Signature.getInstance("MD5withRSA");
            signature.initVerify(pubKey);
            signature.update(content.getBytes());
            return signature.verify(sign);
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }


    private OSS createOSSClient(){
        return new OSSClientBuilder().build(
                aliCloudConfig.getOss().getEndpoint(),
                aliCloudConfig.getAccessKeyId(),
                aliCloudConfig.getAccessKeySecret()
        );
    }

    private Map<String, Object> extractCustomValues(JsonObject jsonObject) {
        Map<String, Object> customValues = new HashMap<>();
        Set<String> reservedKeys = Set.of("fname", "size", "mimeType", "width", "height");
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            if (reservedKeys.contains(entry.getKey())) {
                continue;
            }
            customValues.put(entry.getKey(), toJavaValue(entry.getValue()));
        }
        return customValues;
    }

    private Object toJavaValue(JsonElement jsonElement) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return null;
        }
        if (jsonElement.isJsonPrimitive()) {
            var primitive = jsonElement.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean();
            }
            if (primitive.isNumber()) {
                return primitive.getAsNumber();
            }
            return primitive.getAsString();
        }
        if (jsonElement.isJsonArray()) {
            List<Object> values = new ArrayList<>();
            jsonElement.getAsJsonArray().forEach(item -> values.add(toJavaValue(item)));
            return values;
        }
        if (jsonElement.isJsonObject()) {
            Map<String, Object> values = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : jsonElement.getAsJsonObject().entrySet()) {
                values.put(entry.getKey(), toJavaValue(entry.getValue()));
            }
            return values;
        }
        return jsonElement.toString();
    }

    private void logOssError(OSSException oe){
        log.error("Caught an OSSException, which means your request made it to OSS, "
                + "but was rejected with an error response for some reason.");
        log.error("Error Message:{}", oe.getErrorMessage());
        log.error("Error Code:{}", oe.getErrorCode());
        log.error("Request ID:{}", oe.getRequestId());
        log.error("Host ID:{}", oe.getHostId());
    }
}
