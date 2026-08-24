package com.bank.common.exception;

public final class AuthMessageCode {

    private AuthMessageCode() {
    }

    public static final String USERNAME_EXISTS = "auth_username_exists";
    public static final String AUTH_INVALID = "auth_invalid";
    public static final String USER_DISABLED = "auth_user_disabled";
    public static final String USER_NOT_FOUND = "auth_user_not_found";
    public static final String INVALID_REFRESH_TOKEN = "auth_invalid_refresh_token";
    public static final String INVALID_ACCESS_TOKEN = "auth_invalid_access_token";
    public static final String TOKEN_NOT_REVOCABLE = "auth_token_not_revocable";
    public static final String REVOKE_FAILED = "auth_revoke_failed";
}
