package com.it.zuiwen.ui;
import java.awt.*;
import javax.swing.*;
import static com.it.zuiwen.ui.Preview.*;
public class WindowTest{
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            var window=new JFrame("余烬之境 2.1 · 窗口测试");
            try{
                ui=example(0);
                window.setContentPane(ui);
                window.setBounds(60,50,1000,600);window.setVisible(true);
                var original=window.getBounds();
                var key=ui.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke("F11"));
                var toggle=ui.getActionMap().get(key);
                toggle.actionPerformed(null);
                check(window.isUndecorated()&&window.isShowing());
                check(window.getBounds().equals(window.getGraphicsConfiguration().getBounds()));
                toggle.actionPerformed(null);
                check(!window.isUndecorated()&&window.isShowing()&&original.equals(window.getBounds()));
                System.out.println("PASS fullscreen and restored bounds "+original);
            }finally{window.dispose();}
        });
    }
}
