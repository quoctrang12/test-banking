package com.bank.common.constant;


public final class Endpoint {

    private Endpoint() {
    }

    public static final String AUTH_SERVICE = "AUTH-SERVICE";
    public static final String CUSTOMER_SERVICE = "CUSTOMER-SERVICE";
    public static final String ACCOUNT_SERVICE = "ACCOUNT-SERVICE";

    public static final class Auth {
        private Auth() {
        }

        public static final String AUTH = "/api/auth";

        public static final String USER = "/api/users";
    }

    public static final class Customer {
        private Customer() {
        }

        public static final String CUSTOMER = "/api/customers";
        public static final String CUSTOMER_TYPE = "/api/customer-types";
    }

    public static final class Account {
        private Account() {
        }

        public static final String ACCOUNT = "/api/accounts";
        public static final String TRANSACTION = "/api/transactions";
    }
}
