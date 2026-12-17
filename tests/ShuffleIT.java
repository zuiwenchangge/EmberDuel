package com.it.zuiwen.ui;

import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

/** 同时核对逻辑牌堆和演出中的起飞、落地、补抽顺序。 */
public class ShuffleIT {
    static RaidFight setup(boolean turn,int old,int stock){
        var v=ui.raid;
        v.r=MotionIT.battle(turn?1:2,turn?0:3);
        var f=v.r.route.fight;
        f.enemyHp=f.enemyMax;
        f.round=3;
        if(!turn)f.hand.set(0,28);
        f.draw.clear();
        for(int i=0;i<old;i++)f.draw.add(i%2);
        for(int i=0;i<stock;i++)f.discard.add(i%3==0?v.r.starter:i%2);
        v.r.deck.clear();
        for(var pile:List.of(f.hand,f.draw,f.discard))
            for(int code:pile)v.r.deck.add(new RaidItem(code,false));
        v.refresh();
        return f;
    }
    static void verify(boolean turn,int old,int stock,String picture)throws Exception{
        var f=setup(turn,old,stock);
        var m=DiscardIT.begin(turn?f.hand.size():0);
        var r=m.recycle();
        var result=ui.raid.r.route.fight;
        byte[] saved=RaidCodec.encode(ui.raid.r);
        int n=stock+(turn?f.hand.size():0);
        check(r!=null&&r.oldDraw==old&&r.launched(r.start-1)==0&&r.launched(r.start)==1);
        check(r.arrived(r.end-1)<n&&r.arrived(r.end)==n&&r.launched(r.end)==n);
        check(turn?result.discard.isEmpty():result.discard.equals(List.of(28)));
        if(turn)check(m.discard.landed(m.lastImpact()+r.start)==f.hand.size());
        ui.tick(m.lastImpact());
        var deal=m.deal();
        check(deal!=null&&deal.drawn(r.start)==old&&deal.drawn(r.end)==old&&deal.drawn(r.end+32)==old+1);
        for(int t=0;t<=deal.duration;t++){
            int left=old+r.arrived(t)-deal.drawn(t);
            int right=stock+m.discard.landed(m.lastImpact()+t)-r.launched(t);
            check(left>=0&&right>=0&&r.arrived(t)<=r.launched(t));
            if(t==deal.duration)check(left==result.draw.size()&&right==result.discard.size());
        }
        ui.tick(r.start+378);
        if(picture!=null)snap(picture,1440);
        check(ui.buttons.isEmpty());
        ui.tick(m.lastImpact()+deal.duration-m.age-1);
        check(ui.raid.motion==m);
        ui.tick(1);
        check(ui.raid.motion==null&&Arrays.equals(saved,RaidCodec.encode(ui.raid.r)));
    }
    static void run()throws Exception{
        ui=example();ui.showScreen(GamePanel.Screen.RAID);ui.reduced=false;
        verify(true,2,8,"return");
        verify(false,0,13,"skill");
        verify(false,1,1,null);
        verify(true,0,15,null);
        for(int old:new int[]{0,2}){
            setup(false,old,old==0?0:4);
            var m=DiscardIT.begin(0);
            check(m.recycle()==null);
            ui.tick(800);check(ui.raid.motion==null);
        }
        System.out.println("PASS reshuffle timing, counts, skill and turn draws, empty and large piles, unchanged save");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
