package com.piliofpala.craftstudio.shared.infra.mq.message;

public class Message<T> {
    private String topic;
    private String tag;
    private T payload;

    public Message() {
    }

    public Message(String topic, String tag, T payload) {
        this.topic = topic;
        this.tag = tag;
        this.payload = payload;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public T getPayload() {
        return payload;
    }

    public void setPayload(T payload) {
        this.payload = payload;
    }
}
