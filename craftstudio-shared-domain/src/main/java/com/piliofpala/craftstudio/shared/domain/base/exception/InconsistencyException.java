package com.piliofpala.craftstudio.shared.domain.base.exception;

public class InconsistencyException extends RuntimeException {
    public InconsistencyException(String message) {
        super(message);
    }
    public InconsistencyException(String message, Throwable cause) {
        super(message, cause);
    }

}
