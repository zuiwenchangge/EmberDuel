package com.it.zuiwen.ui;

import com.it.zuiwen.db.DbSettings;
import java.awt.*;
import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** 只保存显示模式与显示器标识，不包含游戏账号、存档或数据库连接信息。 */
public final class WindowMode {
    private static final Path FILE=DbSettings.HOME.resolve("display.txt");
    private static final String FULL="fullscreen ";
    private Rectangle windowBounds;
    private int windowState;
    private boolean remember;
    boolean switching;

    /** 启动页和游戏共用一个窗口，先恢复显示模式再显示第一帧。 */
    public void showWindow(JFrame frame){
        Rectangle monitor=savedScreen();
        if(monitor!=null)change(frame,monitor);
        else frame.setVisible(true);
        remember=true;
    }
    public void toggle(JFrame frame){
        if(switching)return;
        var screen=frame.getGraphicsConfiguration();
        change(frame,screen.getBounds());
        if(remember)save(frame.isUndecorated(),screen.getDevice().getIDstring());
    }
    private void change(JFrame frame,Rectangle monitor){
        switching=true;
        Component focused=frame.getFocusOwner();
        try{
            boolean full=!frame.isUndecorated();
            if(full){
                windowBounds=frame.getBounds();
                windowState=frame.getExtendedState()&~JFrame.ICONIFIED;
            }
            frame.dispose();
            frame.setExtendedState(JFrame.NORMAL);
            frame.setUndecorated(full);
            frame.setBounds(full?monitor:restoredBounds(windowBounds,monitor));
            frame.setVisible(true);
            if(!full)frame.setExtendedState(windowState);
            Component target=focused==null?frame.getContentPane():focused;
            if(!target.requestFocusInWindow())SwingUtilities.invokeLater(()->{
                if(frame.isActive()&&target.isShowing())target.requestFocusInWindow();
            });
        }finally{
            switching=false;
        }
    }

    static void save(boolean full,String device){
        try{
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE,full?FULL+device:"windowed");
        }catch(IOException|SecurityException ignored){
            // 只读环境仍允许本次切换。
        }
    }
    static Rectangle savedScreen(){
        try{
            if(!Files.isRegularFile(FILE)||Files.size(FILE)>1024)return null;
            String mode=Files.readString(FILE).trim();
            if(!mode.startsWith(FULL))return null;
            String name=mode.substring(FULL.length());
            var environment=GraphicsEnvironment.getLocalGraphicsEnvironment();
            for(var device:environment.getScreenDevices()){
                if(device.getIDstring().equals(name))return device.getDefaultConfiguration().getBounds();
            }
            return environment.getDefaultScreenDevice().getDefaultConfiguration().getBounds();
        }catch(IOException|SecurityException ignored){return null;}
    }
    static Rectangle restoredBounds(Rectangle window,Rectangle monitor){
        if(window!=null&&monitor.contains(window.x+window.width/2,window.y+12))return window;
        int w=Math.min(monitor.width,window==null?1280:window.width);
        int h=Math.min(monitor.height,window==null?720:window.height);
        return new Rectangle(monitor.x+(monitor.width-w)/2,monitor.y+(monitor.height-h)/2,w,h);
    }
}
