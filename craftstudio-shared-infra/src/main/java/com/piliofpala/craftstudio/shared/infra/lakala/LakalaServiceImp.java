package com.piliofpala.craftstudio.shared.infra.lakala;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.lkl.laop.sdk.exception.SDKException;
import com.piliofpala.craftstudio.shared.infra.lakala.req.LakalaRequest;
import com.piliofpala.craftstudio.shared.infra.lakala.req.SpecialCreateRequest;
import com.piliofpala.craftstudio.shared.infra.lakala.resp.LakalaResponse;
import com.piliofpala.craftstudio.shared.infra.lakala.resp.SpecialCreateResponse;
import com.piliofpala.craftstudio.shared.infra.lakala.utils.PemUtil;
import com.piliofpala.craftstudio.shared.infra.lakala.utils.Signer;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class LakalaServiceImp implements LakalaService{

    @Autowired
    private Signer signer;

    private static final String Aapp_key = "uIj6CPg1GZAY10dXFfsEAQ==";
    private String Aapp_id = "OP10001369";
    private String Aserial_no = "0198160819d5";
    private static final String PREORDERURL = "https://s2.lakala.com/api/v3/labs/trans/preorder";
    private String SPECIALCREATEURL = "https://s2.lakala.com/api/v3/ccss/counter/order/special_create";

    public static final String HEADER_APPID = "Lklapi-Appid";
    public static final String HEADER_SERIAL = "Lklapi-Serial";
    public static final String HEADER_TIMESTAMP = "Lklapi-Timestamp";
    public static final String HEADER_NONCE = "Lklapi-Nonce";
    public static final String HEADER_SIGNATURE = "Lklapi-Signature";

    @Value("${lakala.private-key-content:null}")
    private String privateKeyContent;

    @Value("${lakala.public-key-content:null}")
    private String publicKeyContent;

    @Value("${lakala.lakala-public-key-content:null}")
    private String lakalaPublicKeyContent;

    private final HttpClient httpClient = HttpClient.newBuilder().build();

    public String getPrivateKeyContent() {
        return privateKeyContent;
    }

    public String getPublicKeyContent() {
        return publicKeyContent;
    }

    private final String buildMessage(String appid, String serialNo, String nonce, long timestamp, String body)
            throws IOException {
        return appid + "\n"
                + serialNo + "\n"
                + timestamp + "\n"
                + nonce + "\n"
                + body + "\n";
    }

    @Override
    public LakalaService useTestEnv() {
        SPECIALCREATEURL = "https://test.wsmsd.cn/sit/api/v3/ccss/counter/order/special_create";
        return this;
    }

    @Override
    public LakalaService useProdEnv() {
        SPECIALCREATEURL = "https://s2.lakala.com/api/v3/ccss/counter/order/special_create";
        return this;
    }

    @Override
    public SpecialCreateResponse specialCreate(SpecialCreateRequest request) throws Exception {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        LocalDateTime now = LocalDateTime.now();
        String currentTimestamp = now.format(formatter);

        request.initDefaults();

        String url = SPECIALCREATEURL;
        LakalaRequest<SpecialCreateRequest> specialCreateDtoCommonRequest = new LakalaRequest<SpecialCreateRequest>();
        specialCreateDtoCommonRequest.setReq_time(currentTimestamp);
        specialCreateDtoCommonRequest.setVersion("3.0");
        specialCreateDtoCommonRequest.setReq_data(request);
        String jsonStr = JSON.toJSONString(specialCreateDtoCommonRequest);
        String token = this.getToken(jsonStr);
        
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", token)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonStr, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        System.out.print("specialCreate RESULT----{}"+response.body());
        
        LakalaResponse<SpecialCreateResponse> objectsCity = JSON.parseObject(response.body(), new TypeReference<LakalaResponse<SpecialCreateResponse>>(){});
        SpecialCreateResponse resp_data = objectsCity.getResp_data();
        return resp_data;
    }

    public String getToken(String body) throws SDKException, IOException {
        String appid = Aapp_id;
        String serial_no = Aserial_no;
        long l = System.currentTimeMillis() / 1000;
        String timestamp = String.valueOf(l);
        String nonce_str = "123456789012";
        String sign = appid+"\n"+serial_no+"\n"+timestamp+"\n"+nonce_str+"\n"+body+"\n";
        String message = buildMessage(appid, serial_no,nonce_str, l, body);
        
        PrivateKey merchantPrivateKey = PemUtil.loadPrivateKey(
            new ByteArrayInputStream(privateKeyContent.getBytes(StandardCharsets.UTF_8))
        );
        
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        Signer.SignatureResult signature = signer.sign(bytes, merchantPrivateKey, serial_no);
        System.out.println(sign);
        String str = "appid=\""+appid+"\",serial_no=\""+serial_no+"\",timestamp=\""+timestamp+"\",nonce_str=\""+nonce_str+"\",signature=\""+signature.getSign()+"\"";
        String cipherText = "LKLAPI-SHA256withRSA" +" "+str;
        System.out.println(cipherText);
        return cipherText;
    }


    /**
     * 验证拉卡拉响应/回调签名。
     *
     * headersStr格式: LKLAPI-SHA256withRSA timestamp="1779346801",nonce_str="M3atmsfnhS6V",signature="..."
     */
    @Override
    public boolean verifySignature(String headersStr, String body) {
        AuthHeader authHeader = parseAuthHeader(headersStr);
        
        String timestamp = authHeader.timestamp;
        String nonceStr = authHeader.nonceStr;
        String receivedSignature = authHeader.signature;
        
        try {
            String preSignData = timestamp + "\n" + nonceStr + "\n" + body + "\n";
            
            X509Certificate lklCertificate = loadCertificateFromResource();
            
            return verify(lklCertificate, preSignData.getBytes(StandardCharsets.UTF_8), receivedSignature);
        } catch (Exception e) {
            throw new IllegalStateException("拉卡拉响应验签失败", e);
        }
    }

    private X509Certificate loadCertificateFromResource() throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("cer/lakala_platform_public_key.cer");
        if (inputStream == null) {
            throw new FileNotFoundException("找不到拉卡拉平台公钥证书文件: cer/lakala_platform_public_key.cer");
        }
        return loadCertificate(inputStream);
    }

    private AuthHeader parseAuthHeader(String headersStr) {
        if (headersStr == null || headersStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Authorization header不能为空");
        }
        
        String trimmed = headersStr.trim();
        
        if (!trimmed.startsWith("LKLAPI-SHA256withRSA")) {
            throw new IllegalArgumentException("Authorization header格式错误，应以LKLAPI-SHA256withRSA开头");
        }
        
        String paramsStr = trimmed.substring("LKLAPI-SHA256withRSA".length()).trim();
        
        Map<String, String> params = new java.util.HashMap<>();
        String[] pairs = paramsStr.split(",");
        for (String pair : pairs) {
            pair = pair.trim();
            if (pair.isEmpty()) {
                continue;
            }
            
            int equalIndex = pair.indexOf('=');
            if (equalIndex > 0) {
                String key = pair.substring(0, equalIndex).trim();
                String value = pair.substring(equalIndex + 1).trim();
                
                if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
                    value = value.substring(1, value.length() - 1);
                }
                
                params.put(key, value);
            }
        }
        
        String timestamp = params.get("timestamp");
        String nonceStr = params.get("nonce_str");
        String signature = params.get("signature");
        
        if (timestamp == null || timestamp.isEmpty()) {
            throw new IllegalArgumentException("缺少timestamp参数");
        }
        if (nonceStr == null || nonceStr.isEmpty()) {
            throw new IllegalArgumentException("缺少nonce_str参数");
        }
        if (signature == null || signature.isEmpty()) {
            throw new IllegalArgumentException("缺少signature参数");
        }
        
        return new AuthHeader(timestamp, nonceStr, signature);
    }

    private static class AuthHeader {
        String timestamp;
        String nonceStr;
        String signature;
        
        AuthHeader(String timestamp, String nonceStr, String signature) {
            this.timestamp = timestamp;
            this.nonceStr = nonceStr;
            this.signature = signature;
        }
    }

    private String normalizeHeader(String value) {
        return stripQuote(value).trim();
    }

    private String stripQuote(String value) {
        if (value == null) {
            return "";
        }
        String trimValue = value.trim();
        if (trimValue.length() >= 2 && trimValue.startsWith("\"") && trimValue.endsWith("\"")) {
            return trimValue.substring(1, trimValue.length() - 1);
        }
        return trimValue;
    }

    private String normalizeNullable(String value) {
        return value == null ? "" : value;
    }

    /**
     * 签名验证
     * @param certificate
     * @param message
     * @param signature
     * @return
     */
    private boolean verify(X509Certificate certificate, byte[] message, String signature) {
        try {
            Signature sign = Signature.getInstance("SHA256withRSA");
            sign.initVerify(certificate);
            sign.update(message);
            byte[] signatureB = Base64.decodeBase64(signature);
            return sign.verify(signatureB);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("当前Java环境不支持SHA256withRSA", e);
        } catch (SignatureException e) {
            throw new RuntimeException("签名验证过程发生了错误", e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException("无效的证书", e);
        }
    }

    private X509Certificate loadCertificate(InputStream inputStream) {
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(inputStream);
            String publicKeyBase64 = org.apache.commons.codec.binary.Base64.encodeBase64String(cert.getPublicKey().getEncoded());
            System.out.println(publicKeyBase64);
            cert.checkValidity();        
            return cert;
        } catch (CertificateExpiredException e) {        
            throw new RuntimeException("证书已过期", e);
        } catch (CertificateNotYetValidException e) {        
            throw new RuntimeException("证书尚未生效", e);
        } catch (CertificateException e) {        
            throw new RuntimeException("无效的证书", e);
        }
    }

}
