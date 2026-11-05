package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleRequest;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.piliofpala.craftstudio.shared.infra.cloud.auth.ICloudAuthService;
import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config.AliCloudConfig;
import com.piliofpala.craftstudio.shared.infra.cloud.storage.dto.ObjectStorageTempAuthConfig;
import com.piliofpala.craftstudio.shared.infra.cloud.storage.dto.StsToken;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AliCloudAuthService implements ICloudAuthService {
    @Resource
    private AliCloudConfig aliCloudConfig;

    @Override
    public <ID> StsToken getStsToken(ID id) {
        DefaultProfile.addEndpoint(
                aliCloudConfig.getSts().getRegion(),
                "Sts",
                aliCloudConfig.getSts().getEndpoint()
        );
        IClientProfile profile = DefaultProfile.getProfile(
                aliCloudConfig.getSts().getRegion(),
                aliCloudConfig.getAccessKeyId(),
                aliCloudConfig.getAccessKeySecret()
        );
        AssumeRoleRequest request = new AssumeRoleRequest();
        request.setSysMethod(MethodType.POST);
        request.setRoleArn(this.aliCloudConfig.getSts().getRoleArn());
        request.setRoleSessionName(id.toString());
        //request.setRoleSessionName("");
        request.setPolicy((String)null);
        request.setDurationSeconds(3600L);//1个小时
        DefaultAcsClient client = null;
        try {
            client = new DefaultAcsClient(profile);
            AssumeRoleResponse response = client.getAcsResponse(request);
            StsToken stsToken = new StsToken();
            stsToken.setAccessKeyId(response.getCredentials().getAccessKeyId());
            stsToken.setAccessKeySecret(response.getCredentials().getAccessKeySecret());
            stsToken.setSecurityToken(response.getCredentials().getSecurityToken());
            stsToken.setExpiration(response.getCredentials().getExpiration());
            return stsToken;
        } catch (ClientException ex) {
            log.error(ex.getMessage());
        } finally {
            if (client != null) {
                client.shutdown();
            }
        }
        return null;
    }

    @Override
    public <ID> ObjectStorageTempAuthConfig getObjectStorageTempAuthConfig(ID uid) {
        var stsToken = getStsToken(uid);
        var config = new ObjectStorageTempAuthConfig();
        config.setStsToken(stsToken);
        config.setBucket(aliCloudConfig.getOss().getRawBucket());
        config.setRegion(aliCloudConfig.getOss().getRegion());
        return config;
    }


}
