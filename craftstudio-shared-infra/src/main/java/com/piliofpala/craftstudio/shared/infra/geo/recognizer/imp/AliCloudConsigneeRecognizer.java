package com.piliofpala.craftstudio.shared.infra.geo.recognizer.imp;

import com.alibaba.fastjson2.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.address_purification.model.v20191118.*;
import com.aliyuncs.profile.DefaultProfile;
import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Address;
import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Consignee;
import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config.AliCloudConfig;
import com.piliofpala.craftstudio.shared.infra.geo.recognizer.IConsigneeRecognizer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AliCloudConsigneeRecognizer implements IConsigneeRecognizer {
    @Resource
    private AliCloudConfig aliCloudConfig;
    private DefaultProfile profile;
    private IAcsClient client;

    @PostConstruct
    public void init() {
        // Spring容器注入aliCloudConfig后执行
        this.profile = DefaultProfile.getProfile(
                "cn-hangzhou",
                aliCloudConfig.getAccessKeyId(),
                aliCloudConfig.getAccessKeySecret()
        );
        this.client = new DefaultAcsClient(profile);
    }

    @Override
    public Consignee recognize(String text) {
        try {
            text = cleanText(text);
            ExtractExpressRequest request = new ExtractExpressRequest();
            request.setAppKey(aliCloudConfig.getAddrp().getAppKey());
            request.setServiceCode("addrp");
            request.setText(text);
            ExtractExpressResponse response = client.getAcsResponse(request);
            String data = response.getData();
            var result = JSONObject.parse(data);
            var express = result.getJSONObject("express_extract");
            if(express == null){
                log.error("收货人识别失败:{}",data);
                return null;
            }
            String name = express.getString("per");
            String phone = express.getString("tel");
            String detailAddress = express.getString("addr_info");
            Consignee consignee = new Consignee();
            consignee.setName(name);
            consignee.setPhone(phone);
            Address address = new Address();
            address.setTerminalRegionCode(extractRegionCode(text));
            address.setDetailAddress(detailAddress);
            consignee.setAddress(address);
            return consignee;
        }catch (Exception e) {
            log.error("收货人识别失败:{}", e.getMessage(), e);
            return null;
        }
    }

    private String cleanText(String text){
        text = text.replace("-"," ");
        return text;
    }

    private String extractRegionCode(String text){
        try {
            GetAddressDivisionCodeRequest request = new GetAddressDivisionCodeRequest();
            request.setAppKey(aliCloudConfig.getAddrp().getAppKey());
            request.setServiceCode("addrp");
            request.setText(text);
            GetAddressDivisionCodeResponse response = client.getAcsResponse(request);
            String data = response.getData();
            var result = JSONObject.parse(data);
            var divisionInfo = result.getJSONObject("division_info");
            if(divisionInfo==null){
                log.error("地址编码识别失败:{}",data);
                return null;
            }
            var divcode = divisionInfo.getString("divcode");
            if(divcode==null || divcode.length()<9){
                log.error("地址编码识别失败:{}",data);
                return null;
            }
            return "CN-"+divcode.substring(0,9);//只取乡镇街道级别
        }catch (Exception e) {
            log.error("地址编码识别失败:{}", e.getMessage(), e);
            return null;
        }
    }


}
