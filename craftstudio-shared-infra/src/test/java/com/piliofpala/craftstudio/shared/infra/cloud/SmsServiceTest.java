package com.piliofpala.craftstudio.shared.infra.cloud;

import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.AliCloudSmsService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class SmsServiceTest {
    @Autowired
    AliCloudSmsService aliCloudSmsService;
    @Test
    public void testSmsCode(){
        aliCloudSmsService.sendSmsCode("15313127082","134387");
    }
}
