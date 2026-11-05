package com.piliofpala.craftstudio.shared.infra.exception;

public class DBException extends RuntimeException {
    public DBException(String message) {
        super(message);
    }
}
