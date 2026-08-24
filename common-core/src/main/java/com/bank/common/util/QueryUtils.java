package com.bank.common.util;

public final class QueryUtils {

    private QueryUtils() {
    }

    public static String camelToSnake(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
}
