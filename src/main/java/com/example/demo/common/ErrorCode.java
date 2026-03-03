package com.example.demo.common;

public class ErrorCode {
    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int SERVER_ERROR = 500;

    public static final int USERNAME_PASSWORD_ERROR = 1001;
    public static final int ACCOUNT_DISABLED = 1002;
    public static final int OLD_PASSWORD_ERROR = 1003;

    public static final int ACCOUNT_NOT_FOUND = 2001;
    public static final int ACCOUNT_FROZEN = 2002;
    public static final int INSUFFICIENT_BALANCE = 2003;

    public static final int EXCEED_SINGLE_LIMIT = 3001;
    public static final int EXCEED_DAILY_LIMIT = 3002;
    public static final int TRANSFER_ORDER_NOT_FOUND = 3003;
    public static final int TRANSFER_ORDER_STATUS_ERROR = 3004;
    public static final int COUNTER_ACCOUNT_NOT_FOUND = 3005;
}