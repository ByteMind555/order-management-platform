package com.anz.retail.core.order.exception;

public class RequestValidationException extends RuntimeException
{
    public RequestValidationException(String message) {
        super(message);
    }
}
