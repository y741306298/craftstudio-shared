package com.piliofpala.craftstudio.shared.domain.base.exception;

/**
 * 业务不允许异常
 */
public class BusinessNotAllowException extends RuntimeException {
    public interface BusinessExceptionCode {
        int badParams = 400;
        int forbidden = 403;

    }

    private int exceptionCode;

    public int getExceptionCode() {
        return exceptionCode;
    }

    public void setExceptionCode(int exceptionCode) {
        this.exceptionCode = exceptionCode;
    }

    public BusinessNotAllowException(int exceptionCode, String message) {
        super(message);
        this.exceptionCode = exceptionCode;
    }

    public BusinessNotAllowException(int exceptionCode, String message, Throwable cause) {
        super(message, cause);
        this.exceptionCode = exceptionCode;
    }

    public static BusinessNotAllowException badParamsException(String message) {
        return new BusinessNotAllowException(BusinessExceptionCode.badParams, message);
    }
    public static BusinessNotAllowException forbiddenException(String message) {
        return new BusinessNotAllowException(BusinessExceptionCode.forbidden, message);
    }
}
