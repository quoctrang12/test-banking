package com.bank.common.exception;

import com.bank.common.model.ApiMessageField;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.List;

@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final transient List<ApiMessageField> fields;

    public BusinessException(String messageCode) {
        this(HttpStatus.BAD_REQUEST, messageCode, null);
    }

    public BusinessException(HttpStatus status, String messageCode) {
        this(status, messageCode, null);
    }

    public BusinessException(HttpStatus status, String messageCode, List<ApiMessageField> fields) {
        super(messageCode);
        this.status = status;
        this.fields = fields;
    }
}
