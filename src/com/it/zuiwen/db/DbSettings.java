package com.it.zuiwen.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/** 本机连接信息放在独立配置文件中，不打进 JAR。 */
public record DbSettings(int port, String database, String user, String protectedPassword) {
    private static Path home(){
        String custom=System.getProperty("ember.home");
        if(custom!=null&&!custom.isBlank())return Path.of(custom);
        if(!Boolean.getBoolean("ember.packaged"))return Path.of(".local");
        String local=System.getenv("LOCALAPPDATA");
        return local==null||local.isBlank()?Path.of(System.getProperty("user.home"),".emberduel"):Path.of(local,"EmberDuel");
    }
    public static final Path HOME=home();
    public static final Path FILE=HOME.resolve("mysql.properties");
    public static final Path SQLITE=HOME.resolve("ember.db");
    private static final Path MODE=HOME.resolve("storage.txt");
    public static boolean localMode(){
        if(!Files.isRegularFile(FILE))return true;
        try{return Files.isRegularFile(MODE)&&Files.readString(MODE).trim().equals("sqlite");}
        catch(IOException e){return false;}
    }
    public static void chooseLocal(boolean local)throws IOException{
        Files.createDirectories(HOME);
        Files.writeString(MODE,local?"sqlite":"mysql");
    }

    public DbSettings {
        if (port<1 || port>65535 || !database.matches("[A-Za-z0-9_]{1,64}") || user.isBlank())
            throw new IllegalArgumentException("请检查端口、库名和用户名");
    }

    public static DbSettings load(Path file) throws IOException {
        Properties props = new Properties();
        try (var in = Files.newInputStream(file)) { props.load(in); }
        return new DbSettings(Integer.parseInt(props.getProperty("port","3306")),
                props.getProperty("database",""), props.getProperty("user",""),
                props.getProperty("protectedPassword",""));
    }

    public DbSettings save(Path file, String password, boolean remember) throws IOException {
        Properties props = new Properties();
        props.setProperty("port", String.valueOf(port));
        props.setProperty("database", database);
        props.setProperty("user", user);
        String encrypted = remember ? protect(password,true) : "";
        if (remember) props.setProperty("protectedPassword",encrypted);
        Path dir = file.toAbsolutePath().getParent();
        Files.createDirectories(dir);
        Path tmp = Files.createTempFile(dir,"db",".tmp");
        try {
            try (var out = Files.newOutputStream(tmp)) { props.store(out,"EmberDuel / localhost"); }
            Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(tmp); }
        return new DbSettings(port,database,user,encrypted);
    }

    public MySqlAccounts reopen() throws IOException {
        if (protectedPassword.isEmpty()) throw new IOException("未记住密码");
        return new MySqlAccounts(this,protect(protectedPassword,false));
    }

    // 仅在勾选记住时使用 Windows 当前用户的 DPAPI。口令通过匿名管道传递。
    private static String protect(String value, boolean encrypt) throws IOException {
        String method = encrypt ? "Protect" : "Unprotect";
        String command = "$ErrorActionPreference='Stop'; Add-Type -AssemblyName System.Security; "
                + "$b=[Convert]::FromBase64String([Console]::ReadLine()); "
                + "$v=[Security.Cryptography.ProtectedData]::"+method
                + "($b,$null,[Security.Cryptography.DataProtectionScope]::CurrentUser); "
                + "[Console]::Write([Convert]::ToBase64String($v))";
        String shell = Path.of(System.getenv("SystemRoot"),"System32","WindowsPowerShell","v1.0","powershell.exe").toString();
        var process = new ProcessBuilder(shell,"-NoProfile","-NonInteractive","-Command",command)
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try {
            String data = encrypt ? Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)) : value;
            try (var pipe=process.getOutputStream()) {pipe.write((data+"\n").getBytes(StandardCharsets.US_ASCII));}
            if (!process.waitFor(12,TimeUnit.SECONDS) || process.exitValue()!=0) throw new IOException("DPAPI");
            String out = new String(process.getInputStream().readAllBytes(),StandardCharsets.US_ASCII).trim();
            if (encrypt && out.isEmpty()) throw new IOException("DPAPI");
            return encrypt ? out : new String(Base64.getDecoder().decode(out),StandardCharsets.UTF_8);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(e);
        } finally { if (process.isAlive()) process.destroyForcibly(); }
    }
}
