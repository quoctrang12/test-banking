package com.bank.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String messageCode) {
        super(HttpStatus.NOT_FOUND, messageCode);
    }
}
