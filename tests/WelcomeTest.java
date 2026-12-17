package com.it.zuiwen.ui;

import com.it.zuiwen.db.DbSettings;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;

/** 验证实际账号页在不同窗口尺寸下的输入框、点击区域与导航。 */
public final class WelcomeTest {
    private static void layout(int width,int count){
        Rectangle bounds=new Rectangle(width*809/1440,0,width*554/1440,width*9/16);
        int n=0;
        for(var field:ui.fields)if(field.isVisible()){
            n++;
            check(bounds.contains(field.getBounds()));
            for(var button:ui.buttons.values()){
                double s=width/1440.;
                check(!field.getBounds().intersects(button.x*s,button.y*s,button.width*s,button.height*s));
            }
        }
        check(count==n);
        for(var a:ui.buttons.entrySet())for(var b:ui.buttons.entrySet())
            if(a.getKey()<b.getKey())check(!a.getValue().intersects(b.getValue()));
    }
    private static void verify() throws Exception {
        ui=new GamePanel();
        for(int width:new int[]{960,1440,1920}){
            ui.reduced=width==960;
            check(ui.screen==REGISTER);
            snap("welcome-register-"+width,width);
            layout(width,4);
            clickButton(7);check(ui.screen==LOGIN);
            snap("welcome-login-"+width,width);
            layout(width,3);
            ui.code.setText("test");
            clickButton(13);
            check(ui.code.getText().isEmpty()&&ui.codeText.length()==5);
            clickButton(26);check(ui.screen==FIND);
            frame(width);layout(width,1);
            ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==LOGIN);
            frame(width);clickButton(16);check(ui.screen==DATABASE);
            frame(width);layout(width,4);
            clickButton(5);check(ui.screen==LOGIN);
            frame(width);clickButton(8);
        }
        System.out.println("PASS login, registration, code refresh, settings, recovery and field bounds at 960/1440/1920");
    }
    public static void main(String[] args)throws Exception{
        if(!DbSettings.HOME.toString().contains("local-it-"))throw new IllegalArgumentException("Use isolated test home");
        SwingUtilities.invokeAndWait(()->{
            try{verify();}catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
