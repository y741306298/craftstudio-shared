package com.piliofpala.craftstudio.shared.infra.cloud;

import com.piliofpala.craftstudio.shared.infra.cloud.storage.IStorageService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class OssTest {
    @Autowired
    IStorageService storageService;
    @Test
    public void testObjectCopy(){
        long start = System.currentTimeMillis();
        storageService.copy(
                "craftstudio-ordering-test","asset/org/2050484765549539330/69f75022a9ab32a7648d5093/rawFile.tif",
                "craftstudio-ordering-test","test/copy3.tif");
        System.out.println("Cost time: "+(System.currentTimeMillis()-start));
    }
}
