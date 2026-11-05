package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config.AliCloudConfig;
import com.piliofpala.craftstudio.shared.infra.cloud.sms.ISmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.aliyun.core.utils.ParseUtil.toJSONString;

@Slf4j
@Service
public class  AliCloudSmsService implements ISmsService {
    @Autowired
    AliCloudConfig aliCloudConfig;
    @Override
    public boolean sendSmsCode(String phoneNumber, String code) {
        try {
            // 初始化请求客户端
            Client client = createClient();
            // 构造请求对象，请填入请求参数值
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phoneNumber)
                    .setSignName(aliCloudConfig.getSms().getSignName())
                    .setTemplateCode(aliCloudConfig.getSms().getTemplateCode())
                    .setTemplateParam("{\"code\":\""+code+"\"}");

            // 获取响应对象
            SendSmsResponse sendSmsResponse = client.sendSms(sendSmsRequest);
            // 响应包含服务端响应的 body 和 headers
            log.info(toJSONString(sendSmsResponse));
            return sendSmsResponse.statusCode == 200;
        }catch (Exception exception) {
            log.error(exception.getMessage());
            return false;
        }
    }

    public Client createClient() throws Exception {
        Config config = new Config()
                .setAccessKeyId(aliCloudConfig.getAccessKeyId())
                .setAccessKeySecret(aliCloudConfig.getAccessKeySecret());

        // 配置 Endpoint
        config.endpoint = aliCloudConfig.getSms().getEndpoint();

        return new Client(config);
    }
}
