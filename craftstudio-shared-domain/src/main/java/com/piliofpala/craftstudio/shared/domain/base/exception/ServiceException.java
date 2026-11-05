package com.piliofpala.craftstudio.shared.domain.base.exception;

public class ServiceException extends DomainException {
    public ServiceException(String message) {
        super(message);
    }
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }

}
