package com.bank.common.exception;

public final class ApiMessageCode {

    private ApiMessageCode() {
    }

    public static final String BAD_REQUEST = "bad_request";
    public static final String VALIDATION_FAILED = "validation_failed";
    public static final String RESOURCE_NOT_FOUND = "resource_not_found";
    public static final String UNAUTHORIZED = "unauthorized";
    public static final String ACCESS_DENIED = "access_denied";
    public static final String INTERNAL_ERROR = "internal_error";
    public static final String DATA_CONFLICT = "data_conflict";
    public static final String CONCURRENT_UPDATE = "concurrent_update";
    public static final String RESOURCE_BUSY = "resource_busy";
}
