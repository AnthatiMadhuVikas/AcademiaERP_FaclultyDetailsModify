package com.example.erp.exception;

/** Expected, user-correctable error. Never becomes a 500. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
