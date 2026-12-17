package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.*;
import static com.it.zuiwen.ui.Preview.*;

/** 在同一渲染管线比较缩放与缓存。耗时仅记录，不把机器负载当成正确性条件。 */
public final class PerformanceTest {
    private static final int W=1920,H=1080,N=16;
    private static long paint(BufferedImage source,BufferedImage target,boolean cache,int n){
        Graphics2D g=target.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.scale(W/1440.,H/810.);
        long before=System.nanoTime();
        for(int i=0;i<n;i++){
            if(cache)SceneCache.draw(g,source,0,0,1440,810);
            else g.drawImage(source,0,0,1440,810,null);
        }
        long time=System.nanoTime()-before;
        g.dispose();
        return time;
    }
    private static void rendering()throws Exception{
        BufferedImage source;
        try(var input=PerformanceTest.class.getResourceAsStream("/art/climb.png")){
            source=ImageIO.read(input);
        }
        BufferedImage target=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
        paint(source,target,false,4);
        int[] before=target.getRGB(0,0,W,H,null,0,W);
        paint(source,target,true,4);
        check(Arrays.equals(before,target.getRGB(0,0,W,H,null,0,W)));
        long[] plain=new long[3],cached=new long[3];
        for(int i=0;i<3;i++){
            plain[i]=paint(source,target,false,N);cached[i]=paint(source,target,true,N);
        }
        Arrays.sort(plain);Arrays.sort(cached);
        System.out.printf("PASS 1920x1080, identical pixels, background only, median of 3 x %d: %.3f -> %.3f ms/frame%n",
                N,plain[1]/1e6/N,cached[1]/1e6/N);
        // HiDPI、裁剪和移动镜头。两遍缓存读写均不得覆盖裁剪范围。
        for(int size:new int[]{500,600,500}){
            Graphics2D g=target.createGraphics();
            g.setColor(Color.BLACK);g.fillRect(0,0,W,H);
            g.translate(100,80);g.scale(1.5,1.5);g.clipRect(20,10,380,300);
            for(int x:new int[]{0,4,8})SceneCache.draw(g,source,x,0,size,410);
            check(target.getRGB(120,92)==Color.BLACK.getRGB());
            check(target.getRGB(200,160)!=Color.BLACK.getRGB());
            check(target.getRGB(720,400)==Color.BLACK.getRGB());
            g.dispose();
        }
        SceneCache.clear();
        System.out.println("PASS zoom, pan, HiDPI and clipping");
    }
    private static void timing(){
        var ui=example(0);
        for(String shortcut:new String[]{"F11","alt ENTER"}){
            KeyStroke key=KeyStroke.getKeyStroke(shortcut);
            check("full".equals(ui.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(key)));
            for(var f:ui.fields)check("full".equals(f.getInputMap().get(key)));
        }
        ui.focus=7;
        var altEnter=new KeyEvent(ui,KeyEvent.KEY_PRESSED,0,KeyEvent.ALT_DOWN_MASK,KeyEvent.VK_ENTER,'\n');
        for(var listener:ui.getKeyListeners())listener.keyPressed(altEnter);
        check(ui.screen==GamePanel.Screen.REGISTER);
        check(ui.frameDelay(true)==20);
        ui.tick(310);
        check(ui.frameDelay(true)==33&&ui.frameDelay(false)>=100);
        ui.reduced=true;check(ui.frameDelay(true)>=100);
        ui.acting=true;check(ui.frameDelay(false)==20);
        var monitor=new Rectangle(-1920,0,1920,1080);
        var window=new Rectangle(40,50,1000,620);
        check(monitor.contains(WindowMode.restoredBounds(window,monitor)));
        check(window.equals(WindowMode.restoredBounds(window,new Rectangle(0,0,1920,1080))));
        System.out.println("PASS Alt+Enter no submit, idle throttle, active settlement, missing-screen fallback");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            try{rendering();timing();}catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
