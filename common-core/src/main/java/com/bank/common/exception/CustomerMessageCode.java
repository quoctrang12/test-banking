package com.bank.common.exception;

public final class CustomerMessageCode {

    private CustomerMessageCode() {
    }

    public static final String CUSTOMER_NOT_FOUND = "customer_not_found";
    public static final String CUSTOMER_EMAIL_EXISTS = "customer_email_exists";
    public static final String CUSTOMER_TYPE_NOT_FOUND = "customer_type_not_found";
    public static final String CUSTOMER_USER_NOT_FOUND = "customer_user_not_found";
    public static final String AUTH_SERVICE_UNAVAILABLE = "auth_service_unavailable";
}
