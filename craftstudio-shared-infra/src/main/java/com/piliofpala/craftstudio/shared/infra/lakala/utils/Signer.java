package com.piliofpala.craftstudio.shared.infra.lakala.utils;

import org.apache.commons.codec.binary.Base64;

import java.security.*;

public interface Signer {
    SignatureResult sign(byte[] message, PrivateKey privateKey, String certificateSerialNumber);

    class SignatureResult {
        String sign;
        String certificateSerialNumber;

        public SignatureResult(String sign, String serialNumber) {
            this.sign = sign;
            this.certificateSerialNumber = serialNumber;
        }

        public String getSign() {
            return sign;
        }

        public void setSign(String sign) {
            this.sign = sign;
        }

        public String getCertificateSerialNumber() {
            return certificateSerialNumber;
        }

        public void setCertificateSerialNumber(String certificateSerialNumber) {
            this.certificateSerialNumber = certificateSerialNumber;
        }
    }
}
