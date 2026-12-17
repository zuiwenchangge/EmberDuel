package com.it.zuiwen.ui;

import com.it.zuiwen.db.DbSettings;
import java.nio.file.Files;
import javax.swing.*;
import static com.it.zuiwen.ui.Preview.*;

/** 隔离偏好文件，模拟按快捷键、重启、恢复窗口模式，测试后关闭所有测试窗口。 */
public final class WindowModeTest {
    private static JFrame launch(){
        JFrame frame=new JFrame("2.5 · 窗口偏好测试");
        ui=example();
        frame.setContentPane(ui);
        frame.setBounds(40,30,1000,610);
        ui.showWindow(frame);
        return frame;
    }
    private static void verify(){
        var first=launch();
        try{
            check(!ui.fullscreen());
            ui.name.setText("余烬旅人");
            var shortcut=ui.name.getInputMap().get(KeyStroke.getKeyStroke("alt ENTER"));
            ui.name.getActionMap().get(shortcut).actionPerformed(null);
            check(ui.fullscreen()&&ui.name.getText().equals("余烬旅人"));
            check(first.getBounds().equals(first.getGraphicsConfiguration().getBounds()));
            check(WindowMode.savedScreen()!=null);
        }finally{first.dispose();}
        var second=launch();
        try{
            check(ui.fullscreen()&&second.getBounds().equals(second.getGraphicsConfiguration().getBounds()));
            var shortcut=ui.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke("F11"));
            ui.getActionMap().get(shortcut).actionPerformed(null);
            check(!ui.fullscreen()&&second.isShowing()&&second.getWidth()==1000);
            check(WindowMode.savedScreen()==null);
            System.out.println("PASS 2.5 fullscreen, Alt+Enter, persisted mode on relaunch and F11 window restore");
        }finally{second.dispose();}
    }
    public static void main(String[] args)throws Exception{
        if(!DbSettings.HOME.toString().contains("local-it-")||Files.exists(DbSettings.HOME.resolve("display.txt")))
            throw new IllegalArgumentException("Use fresh -Dember.home=build/local-it-<id>");
        SwingUtilities.invokeAndWait(WindowModeTest::verify);
    }
}
