package com.it.zuiwen.db;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Arrays;
import com.it.zuiwen.domain.User;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** 两种数据库共用注册、验证、手机找回和账号隔离逻辑。 */
abstract class JdbcAccounts implements Accounts {
    abstract Connection open() throws SQLException;
    abstract boolean sqlite();
    private static final int ROUNDS = 600_000;
    private static final SecureRandom RNG = new SecureRandom();
    private static final String SELECT =
            "SELECT id, enabled, password_salt, password_hash, iterations, phone_hash FROM ember_accounts WHERE username=?";
    private long accountId;
    private String authenticatedLegacyUser;

    private static byte[] hash(char[] password, byte[] salt, int rounds) throws SQLException {
        if (rounds < 1 || rounds > 5_000_000) throw new SQLException("iterations");
        PBEKeySpec spec = new PBEKeySpec(password, salt, rounds, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new SQLException("PBKDF2", e);
        } finally {
            spec.clearPassword();
        }
    }

    // 前 16 字节为独立随机盐，后 32 字节为手机号校验值。
    private static byte[] phoneHash(String phone, byte[] salt) throws SQLException {
        byte[] value=Arrays.copyOf(salt,48);
        char[] digits=phone.toCharArray();
        try { System.arraycopy(hash(digits,salt,ROUNDS),0,value,16,32); }
        finally { Arrays.fill(digits,'\0'); }
        return value;
    }

    private static byte[] newPhoneHash(String phone) throws SQLException {
        byte[] salt=new byte[16];
        RNG.nextBytes(salt);
        return phoneHash(phone,salt);
    }

    @Override public Result register(String username, char[] password,String phone) throws SQLException {
        if (!User.validPhone(phone)) return Result.WRONG_PHONE;
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        String sql = "INSERT INTO ember_accounts(username,password_salt,password_hash,iterations,phone_hash) VALUES(?,?,?,?,?)";
        try (Connection c = open(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username);
            p.setBytes(2, salt);
            p.setBytes(3, hash(password, salt, ROUNDS));
            p.setInt(4, ROUNDS);
            p.setBytes(5,newPhoneHash(phone));
            p.executeUpdate();
            return Result.REGISTERED;
        } catch (SQLException e) {
            if (e.getErrorCode()==1062 || sqlite()&&e.getErrorCode()==19) return Result.DUPLICATE;
            throw e;
        }
    }

    @Override public Result login(String username, char[] password) throws SQLException {
        accountId=0;
        authenticatedLegacyUser=null;
        try (Connection c = open(); PreparedStatement p = c.prepareStatement(SELECT)) {
            p.setString(1, username);
            try (ResultSet rows = p.executeQuery()) {
                if (!rows.next()) return Result.UNKNOWN;
                if (!rows.getBoolean("enabled")) return Result.DISABLED;
                byte[] actual = hash(password, rows.getBytes("password_salt"), rows.getInt("iterations"));
                if(!MessageDigest.isEqual(actual,rows.getBytes("password_hash")))return Result.WRONG_PASSWORD;
                accountId=rows.getLong("id");
                if(rows.getBytes("phone_hash")==null) {
                    authenticatedLegacyUser=username;
                    return Result.NEED_BIND;
                }
                return Result.SUCCESS;
            }
        }
    }

    @Override public Result bind(String username,String phone) throws SQLException {
        if(!username.equals(authenticatedLegacyUser))return Result.WRONG_PASSWORD;
        if(!User.validPhone(phone))return Result.WRONG_PHONE;
        String sql="UPDATE ember_accounts SET phone_hash=? WHERE username=? AND phone_hash IS NULL AND enabled=1";
        try(var c=open();var p=c.prepareStatement(sql)) {
            p.setBytes(1,newPhoneHash(phone));p.setString(2,username);
            authenticatedLegacyUser=null;
            return p.executeUpdate()==1?Result.SUCCESS:Result.WRONG_PASSWORD;
        }
    }

    @Override public Result lookup(String username) throws SQLException {
        return recovery(username,null,null);
    }

    @Override public Result verifyPhone(String username,String phone) throws SQLException {
        return User.validPhone(phone)?recovery(username,phone,null):Result.WRONG_PHONE;
    }

    @Override public Result reset(String username,String phone,char[] password) throws SQLException {
        return User.validPhone(phone)?recovery(username,phone,password):Result.WRONG_PHONE;
    }

    private Result recovery(String username,String phone,char[] password) throws SQLException {
        try(var c=open();var p=c.prepareStatement(SELECT)) {
            p.setString(1,username);
            byte[] stored,oldSalt;
            try(var rows=p.executeQuery()) {
                if(!rows.next())return Result.UNKNOWN;
                if(!rows.getBoolean("enabled"))return Result.DISABLED;
                stored=rows.getBytes("phone_hash");
                oldSalt=rows.getBytes("password_salt");
            }
            if(stored==null)return Result.NO_PHONE;
            if(phone==null)return Result.FOUND;
            if(!MessageDigest.isEqual(stored,phoneHash(phone,Arrays.copyOf(stored,16))))return Result.WRONG_PHONE;
            if(password==null)return Result.PHONE_OK;
            byte[] salt=new byte[16];
            RNG.nextBytes(salt);
            String sql="UPDATE ember_accounts SET password_salt=?,password_hash=?,iterations=? "
                    +"WHERE username=? AND enabled=1 AND phone_hash=? AND password_salt=?";
            try(var update=c.prepareStatement(sql)) {
                update.setBytes(1,salt);update.setBytes(2,hash(password,salt,ROUNDS));update.setInt(3,ROUNDS);
                update.setString(4,username);update.setBytes(5,stored);update.setBytes(6,oldSalt);
                return update.executeUpdate()==1?Result.RESET:Result.WRONG_PHONE;
            }
        }
    }

    @Override public SaveStore saves(){
        if(accountId==0)throw new IllegalStateException("请先登录");
        return new JdbcSaves(accountId,this::open,()->accountId,sqlite());
    }

}
