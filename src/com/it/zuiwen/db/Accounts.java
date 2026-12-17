package com.it.zuiwen.db;

import java.sql.SQLException;

public interface Accounts {
    default SaveStore saves(){return null;}
    enum Result { REGISTERED, DUPLICATE, SUCCESS, UNKNOWN, WRONG_PASSWORD, DISABLED,
        FOUND, NO_PHONE, NEED_BIND, PHONE_OK, WRONG_PHONE, RESET }

    Result register(String username, char[] password, String phone) throws SQLException;
    Result login(String username, char[] password) throws SQLException;
    Result lookup(String username) throws SQLException;
    Result verifyPhone(String username, String phone) throws SQLException;
    Result reset(String username, String phone, char[] password) throws SQLException;
    Result bind(String username, String phone) throws SQLException;
}
