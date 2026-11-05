package com.piliofpala.craftstudio.shared.infra.cloud.sms;

public interface ISmsService {
    boolean sendSmsCode(String phoneNumber, String code);
}
