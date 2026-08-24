package com.bank.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final long ts = Instant.now().toEpochMilli();
    private final int status;
    private final boolean success;
    private final T data;
    private final String message;
    private final List<ApiMessageField> fields;

    private ApiResponse(int status, boolean success, T data, String message, List<ApiMessageField> fields) {
        this.status = status;
        this.success = success;
        this.data = data;
        this.message = message;
        this.fields = fields;
    }

    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(200, true, null, null, null);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, true, data, null, null);
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        return new ApiResponse<>(status, false, null, message, null);
    }

    public static <T> ApiResponse<T> error(int status, String message, List<ApiMessageField> fields) {
        return new ApiResponse<>(status, false, null, message, fields);
    }
}
