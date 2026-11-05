package com.piliofpala.craftstudio.shared.infra.lakala.utils;

import org.springframework.stereotype.Component;

import java.security.*;
import java.util.Base64;

@Component
public class PrivateKeySigner implements Signer {

    @Override
    public SignatureResult sign(byte[] message, PrivateKey privateKey, String certificateSerialNumber) {
        try {
            Signature sign = Signature.getInstance("SHA256withRSA");
            sign.initSign(privateKey);
            sign.update(message);
            return new SignatureResult(Base64.getEncoder().encodeToString(sign.sign()), certificateSerialNumber);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("当前Java环境不支持SHA256withRSA", e);
        } catch (SignatureException e) {
            throw new RuntimeException("签名计算失败", e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException("无效的私钥", e);
        }
    }

}