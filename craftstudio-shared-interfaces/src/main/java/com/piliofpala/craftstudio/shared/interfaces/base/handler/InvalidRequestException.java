package com.piliofpala.craftstudio.shared.interfaces.base.handler;

public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
