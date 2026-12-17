package com.it.zuiwen.ui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.*;
import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;

/** 用固定时间步进录制同一个 GamePanel，不需要截取桌面。仅录制时需要 ffmpeg。 */
public class Movie {
    private static void render(String mode) throws Exception {
        boolean battleOnly=mode.equals("battle"),tower=mode.equals("tower");
        boolean night=mode.equals("night");
        boolean builds=mode.equals("jobs");
        GamePanel ui=Preview.example(tower||builds||night?0:8);
        ui.animatePages=true;
        ui.setSize(1280,720);
        BufferedImage frame=new BufferedImage(1280,720,BufferedImage.TYPE_3BYTE_BGR);
        byte[] pixels=((DataBufferByte)frame.getRaster().getDataBuffer()).getData();
        String name=night?"night-2.3":builds?"jobs-1.7":tower?"climb-1.7":battleOnly?"battle-1.7":"gameplay";
        String video="build/"+name+"-silent.mp4", audio="build/"+name+".pcm";
        if(battleOnly){
            ui.player="落日旅人";ui.showScreen(GamePanel.Screen.STATS);
            Preview.ui=ui;Preview.allocate(6,10,4);
        }
        byte[] pcm=new byte[Sound.RATE*2/25];
        Process proc=new ProcessBuilder("ffmpeg","-hide_banner","-loglevel","error","-y",
            "-f","rawvideo","-pixel_format","bgr24","-video_size","1280x720","-framerate","25",
            "-i","pipe:0","-c:v","libx264","-crf","17","-preset","veryfast","-pix_fmt","yuv420p",
            "-movflags","+faststart",video).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        try (OutputStream out=proc.getOutputStream();OutputStream mix=new BufferedOutputStream(new FileOutputStream(audio))) {
            if(tower||builds||night){
                Preview.ui=ui;
                Climb.Capture capture=()->{
                    ui.sound.mix(pcm);mix.write(pcm);
                    ui.setSize(1280,720);ui.doLayout();
                    Graphics2D g=frame.createGraphics();ui.paint(g);g.dispose();
                    out.write(pixels);
                };
                if(night)NightTest.reel(capture);else if(builds)BuildTest.demo(capture);else Climb.run(capture);
            }else for(int n=battleOnly?0:-225;n<(battleOnly?555:310);n++) {
                if(battleOnly)combat(ui,n);
                else {
                if(n==-205)ui.name.setText("落日旅人");
                if(n==-199)ui.phone.setText("10000000000");
                if(n==-194)ui.pass.setText("abc123");
                if(n==-183)ui.again.setText("abc123");
                if(n==-170){ui.submit();Preview.awaitForm(ui);}
                if(n==-153)ui.pass.setText("abc123");
                if(n==-142)ui.code.setText(ui.codeText);
                if(n==-125){ui.submit();Preview.awaitForm(ui);}
                if(n==-108)ui.activate(11);
                if(n==-102)ui.activate(43);
                if(n>=-100 && n< -20 && n%4==0) {
                    ui.focus=n< -76?21:n< -36?23:25;
                    ui.activate(ui.focus);
                }
                if(n==-15)ui.focus=12;
                if(n==0){ui.activate(12);ui.key(KeyEvent.VK_SPACE);ui.activate(35);}
                if(n==52)ui.key(KeyEvent.VK_RIGHT);
                if(n==64)ui.activate(0);
                if(n==114){ui.key(KeyEvent.VK_RIGHT);ui.key(KeyEvent.VK_RIGHT);}
                if(n==126)ui.activate(1);
                if(n==176)ui.key(KeyEvent.VK_RIGHT);
                if(n==188)ui.activate(0);
                if(n==240)ui.activate(10);
                }
                ui.tick(40);
                ui.sound.mix(pcm);mix.write(pcm);
                ui.doLayout();
                Graphics2D g=frame.createGraphics();ui.paint(g);g.dispose();
                out.write(pixels);
            }
        }
        if(proc.waitFor()!=0)throw new IOException("编码失败");
        Process mux=new ProcessBuilder("ffmpeg","-hide_banner","-loglevel","error","-y",
            "-i",video,"-f","s16le","-ar",""+Sound.RATE,"-ac","1","-i",audio,
            "-c:v","copy","-c:a","aac","-b:a","96k","-movflags","+faststart",
            "evidence/"+name+".mp4").inheritIO().start();
        if(mux.waitFor()!=0)throw new IOException("混音失败");
    }

    // 每种敌人演示一轮技能，切换时新建测试对局，不写入玩家存档。
    private static void combat(GamePanel ui,int n) {
        if(n==251||n==352||n==453){
            int enemy=n==251?1:n==352?2:3;
            ui.activate(11);
            ui.activate(43);
            Preview.allocate(6,10,4);
            while(ui.d.foe!=enemy)ui.d.next();
            ui.d.special=true;
        }
        if(n==32||n==90||n==148||n==206||n==283||n==384||n==485) {
            ui.key(KeyEvent.VK_RIGHT);
            if(n==90||n==148||n==485)ui.key(KeyEvent.VK_RIGHT);
            if(n==90)ui.key(KeyEvent.VK_RIGHT);
        }
        if(n==47||n==105||n==163||n==221||n==302||n==403||n==504)
            ui.key(KeyEvent.VK_ENTER);
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->{
            try {render(args.length>0?args[0]:"");} catch(Exception ex){throw new RuntimeException(ex);}
        });
    }
}
