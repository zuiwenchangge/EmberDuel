package com.it.zuiwen.ui;

import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;

/** 带有存档、典藏和战绩入口的选角页。使用内存账号，不读取本机存档。 */
public final class JobSelectTest {
    private static void allocation(Loadout.Job job,int width)throws Exception{
        if(width==1440)snap("points-"+job,width);
        else frame(width);
        check(!ui.buttons.containsKey(12)&&!ui.buttons.containsKey(HeroView.RESET_POINTS));
        for(int i=0;i<3;i++){
            check(!ui.buttons.containsKey(20+i*2));
            clickButton(21+i*2);
            frame(width);
            check(ui.points[i]==1);
            clickButton(20+i*2);
            frame(width);
            check(ui.points[i]==0);
        }
        for(int i=0;i<20;i++)ui.activate(i<6?21:i<16?23:25);
        snap("points-"+job+"-ready-"+width,width);
        check(ui.leftover()==0&&ui.buttons.containsKey(12));
        for(int i=0;i<3;i++)check(!ui.buttons.containsKey(21+i*2));
        clickButton(HeroView.RESET_POINTS);
        frame(width);
        check(ui.leftover()==20&&!ui.buttons.containsKey(12));
        clickButton(5);
        check(ui.screen==JOBS);
    }
    private static void verify() throws Exception {
        SaveTest.login(new SaveTest.Fake(),SaveTest.PLAYER);
        ui.activate(11);
        check(ui.screen==JOBS);
        for(int width:new int[]{960,1440,1920}){
            ui.reduced=width==960;
            snap("select-"+width,width);
            check(ui.buttons.keySet().containsAll(java.util.List.of(5,HeroSelect.FACE,HeroSelect.FACE+1,HeroSelect.FACE+2)));
            for(int id:new int[]{68,TransferView.OPEN,CatalogView.OPEN,RaidView.OPEN})check(!ui.buttons.containsKey(id));
            for(var entry:ui.buttons.entrySet()){
                Rectangle box=entry.getValue();
                check(new Rectangle(0,0,1440,810).contains(box));
                for(var other:ui.buttons.entrySet())
                    if(entry.getKey()<other.getKey())check(!box.intersects(other.getValue()));
            }
            for(var job:Loadout.Job.values()){
                int i=job.ordinal();
                frame(width);clickButton(HeroSelect.FACE+i);
                check(ui.screen==JOBS&&ui.job==job);
                ui.tick(300);
                if(width==1440)snap("select-"+job,width);
                else frame(width);
                clickButton(HeroSelect.NEXT_STYLE);
                check(ui.heroView.previewStyle==1);
                frame(width);clickButton(43+i);
                check(ui.screen==STATS&&ui.job==job&&ui.leftover()==20);
                ui.key(KeyEvent.VK_ESCAPE);
                check(ui.screen==JOBS);
                ui.key(KeyEvent.VK_1+i);
                check(ui.screen==STATS&&ui.job==job&&ui.leftover()==20);
                allocation(job,width);
            }
        }
        ui.key(KeyEvent.VK_RIGHT);check(ui.job==Loadout.Job.WARRIOR);
        ui.key(KeyEvent.VK_ENTER);check(ui.screen==STATS);
        System.out.println("PASS job portraits, menu bounds, mouse, hotkeys and back at 960/1440/1920");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            try{verify();}catch(Exception ex){throw new RuntimeException(ex);}
        });
    }
}
