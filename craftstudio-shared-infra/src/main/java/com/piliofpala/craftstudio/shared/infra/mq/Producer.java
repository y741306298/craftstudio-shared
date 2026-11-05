package com.piliofpala.craftstudio.shared.infra.mq;

import com.piliofpala.craftstudio.shared.infra.mq.message.Message;

public interface Producer<T> {
    void send(Message<T> message);
}
