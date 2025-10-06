package com.chalow.rideshare.exception;

public class DataArchivalException extends RuntimeException {
    public DataArchivalException() {
    }

    public DataArchivalException(String message) {
        super(message);
    }

    public DataArchivalException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataArchivalException(Throwable cause) {
        super(cause);
    }

    public DataArchivalException(
            String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
