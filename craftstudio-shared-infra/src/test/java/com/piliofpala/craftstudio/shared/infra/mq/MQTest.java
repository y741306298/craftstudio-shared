package com.piliofpala.craftstudio.shared.infra.mq;

import com.piliofpala.craftstudio.shared.infra.mq.message.Message;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.concurrent.TimeUnit;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("mq-test")
public class MQTest {
    @Autowired
    LogisticsOrderProducer producer;

    @Test
    @Disabled
    public void baseMessage(){
        LogisticsOrderInfo info = new LogisticsOrderInfo();
        info.setOrderId(2080130676494426113L);
        info.setLogisticsOrderId("abcde");
        info.setState("派送中");
        producer.send(new Message<>(
                "mes-logistics", "unit_test", info
        ));
        try {
            TimeUnit.SECONDS.sleep(5);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
