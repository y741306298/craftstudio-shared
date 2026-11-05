package com.piliofpala.craftstudio.shared.infra.exception;

public class CloudServiceException extends RuntimeException {
    public CloudServiceException(String message) {
        super(message);
    }
}
