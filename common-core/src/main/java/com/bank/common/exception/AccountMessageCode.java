package com.bank.common.exception;

public final class AccountMessageCode {

    private AccountMessageCode() {
    }

    public static final String ACCOUNT_NOT_FOUND = "account_not_found";
    public static final String TARGET_ACCOUNT_NOT_FOUND = "target_account_not_found";
    public static final String ACCOUNT_NOT_ACTIVE = "account_not_active";
    public static final String INSUFFICIENT_BALANCE = "account_insufficient_balance";
    public static final String LIMIT_EXCEEDED = "account_transaction_limit_exceeded";
    public static final String AMOUNT_MUST_BE_POSITIVE = "amount_must_be_positive";
    public static final String TRANSFER_SAME_ACCOUNT = "transfer_same_account";
    public static final String INVALID_STATUS_TRANSITION = "invalid_status_transition";
    public static final String CUSTOMER_NOT_FOUND = "account_customer_not_found";
    public static final String CUSTOMER_TYPE_NOT_FOUND = "account_customer_type_not_found";
    public static final String LIMIT_EXCEEDS_CUSTOMER_TYPE = "account_limit_exceeds_customer_type";
    public static final String ACCESS_DENIED = "access_denied";
}
