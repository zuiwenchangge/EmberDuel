package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class RaidScrollTest {
    // 用同一局的不同滚动位置渲染整张路线，固定栏只占用游戏窗口，不重复画进长图。
    static void atlas(Raid r)throws IOException{
        ui.setSize(1440,810);
        int top=RaidScroll.offset(r.route,3000),bottom=RaidScroll.offset(r.route,-3000);
        var sheet=new BufferedImage(956,top-bottom+733,BufferedImage.TYPE_INT_RGB);
        int out=0;
        for(int offset=top;;offset=Math.max(bottom,offset-440)){
            ui.raid.mapOffset=offset;
            int shift=top-offset-77;
            int end=offset==bottom?sheet.getHeight():shift+694;
            var g=sheet.createGraphics();
            g.clipRect(0,out,956,end-out);g.translate(-233,shift);
            ui.paint(g);g.dispose();out=end;
            if(offset==bottom)break;
        }
        ui.raid.mapOffset=0;
        ImageIO.write(sheet,"png",new File("evidence/scroll-full-"+r.map+".png"));
    }
    static void place(Raid r){
        ui.raid.r=r;ui.raid.refresh();
        assert ui.raid.onMap();
    }
    static void inspect(Raid r){
        try{
            place(r);
            var v=ui.raid;
            int f=r.route.floor;
            int w=new int[]{960,1440,1920}[f%3];
            frame(w);
            for(int i=0;i<v.actions.size();i++){
                boolean active=v.actions.get(i).run()!=null;
                assert ui.buttons.containsKey(FIRST+i)==active;
                assert ui.buttons.containsKey(NODE+i)==active:"floor "+f;
            }
            if(f==2||f==7||f==12||f==14||f==15||f==19)snap("scroll-"+r.map+"-floor-"+(f+1),1440);
            if(f==14)atlas(r);
            var before=RaidCodec.encode(r);
            for(int i=0;i<20;i++)v.pageBy(-1);
            frame(960);
            if(f==0)assert !ui.buttons.containsKey(NODE);
            if(f>=15)assert v.mapOffset==0;
            for(int i=0;i<20;i++)v.pageBy(1);
            frame(960);
            ui.key(KeyEvent.VK_SPACE);
            assert v.mapOffset==0;
            assert Arrays.equals(before,RaidCodec.encode(r));
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    static void run(){
        ui=example();ui.showScreen(GamePanel.Screen.RAID);
        for(int i=0;i<3;i++){
            try{
                Raid r=new Raid();r.map=r.job=i;r.starter=2+8*i;
                r.rng.setSeed(37);r.wanderer=true;r.depart();place(r);
                snap("scroll-start-"+i,1440);
                ui.key(KeyEvent.VK_UP);
                assert ui.raid.mapOffset>0;
                ui.key(KeyEvent.VK_H);int saved=ui.raid.mapOffset;
                ui.key(KeyEvent.VK_DOWN);assert saved==ui.raid.mapOffset;
                ui.key(KeyEvent.VK_ESCAPE);ui.key(KeyEvent.VK_HOME);
                assert ui.raid.mapOffset==0;
                ui.key(KeyEvent.VK_I);assert !ui.raid.onMap();
                ui.key(KeyEvent.VK_ESCAPE);assert ui.raid.onMap();
            }catch(IOException e){throw new UncheckedIOException(e);}
            RaidRouteTest.expedition(i,20,RaidScrollTest::inspect);
        }
        System.out.println("PASS scroll navigation, 60 floors, visibility and read-only previews");
    }
    public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(RaidScrollTest::run);}
}
