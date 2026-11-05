package com.piliofpala.craftstudio.shared.infra.mq.imp.rocketmq;

import com.piliofpala.craftstudio.shared.infra.mq.Producer;
import com.piliofpala.craftstudio.shared.infra.mq.message.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

public class RocketMqProducer<T> implements Producer<T> {
    @Autowired
    protected RocketMQTemplate rocketMQTemplate;

    @Override
    public void send(Message<T> message) {
        rocketMQTemplate.convertAndSend(
                message.getTopic()+":"+message.getTag(), message.getPayload()
        );
    }
}
