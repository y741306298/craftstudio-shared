package com.piliofpala.craftstudio.shared.infra.cloud;

import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.AliCloudOssService;
import com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.AliCloudAuthService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class AliCloudAuthServiceTest {
    @Autowired
    AliCloudAuthService aliCloudAuthService;
    @Autowired
    AliCloudOssService aliCloudOssService;
    @Test
    public void testGetStsToken(){
        var uid = 102321;
        var stsToken = aliCloudAuthService.getStsToken(uid);
        log.info("stsToken: {}", stsToken);
        assert stsToken != null;
    }

    @Test
    public void testDeleteObject() {
        var successObjects = aliCloudOssService.batchDeleteObjects(Set.of(
                "2028010339721633793/69a459bb8e0608a198037137.png",
                "2028010339721633793/69a45a98922fc9d9fa0db8cf.png"
        ));
        System.out.println("successObjects: " + successObjects);
    }

    @Test
    public void testObtainObjectUrl() {
        var objectName = aliCloudOssService.obtainObjectNameByUrl(
    "https://craftstudio-oss.oss-cn-beijing.aliyuncs.com/2028010339721633793/69a45a98922fc9d9fa0db8cf.png"
        );
        assert objectName.equals("2028010339721633793/69a45a98922fc9d9fa0db8cf.png");

        assert aliCloudOssService.obtainObjectNameByUrl(
    "https://raw-img-pfyg.oss-cn-hangzhou.aliyuncs.com/123/25895697857417358.jpeg?x-oss-process=image/resize,w_150"
        ).equals("123/25895697857417358.jpeg");
    }

}
