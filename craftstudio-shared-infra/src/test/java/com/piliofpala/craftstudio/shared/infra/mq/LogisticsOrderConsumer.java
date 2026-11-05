package com.piliofpala.craftstudio.shared.infra.mq;

import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.junit.jupiter.api.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.test.context.ActiveProfiles;
@Component
@RocketMQMessageListener(
        topic = "mes-logistics",
        selectorExpression="unit_test",
        consumerGroup = "unit-test-group"
)
@Profile("mq-test")
public class LogisticsOrderConsumer implements RocketMQListener<LogisticsOrderInfo> {
    @Override
    public void onMessage(LogisticsOrderInfo logisticsOrderInfo) {
        System.out.println("收到消息");
        System.out.println("orderId:" + logisticsOrderInfo.getOrderId());
        System.out.println("logisticsOrderId:" + logisticsOrderInfo.getLogisticsOrderId());
        System.out.println("state:" + logisticsOrderInfo.getState());
    }
}
