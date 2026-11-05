package com.piliofpala.craftstudio.shared.application.exception;

public class BadDTOException  extends RuntimeException {
    public BadDTOException(String message) {
        super(message);
    }

    public BadDTOException(String message, Throwable cause) {
        super(message, cause);
    }

    public BadDTOException(Throwable cause) {
        super(cause);
    }

    public BadDTOException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public BadDTOException() {
        super("不合法的数据传输对象");
    }
}
