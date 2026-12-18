package com.it.zuiwen.ui;

import java.awt.Rectangle;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class TreasureRoomIT {
    static void run() throws Exception {
        ui=example();ui.showScreen(GamePanel.Screen.RAID);
        var v=ui.raid;
        int seen=0;
        Raid six=null;
        for(int seed=0;seed<4000&&(six==null||seen!=15);seed++){
            var r=v.r=SalvageTest.expedition(seed);
            v.refresh();
            int n=v.actions.size()-1;
            assert n>=3&&n<=6;
            if((seen&(1<<(n-3)))==0){
                snap("count-"+n,960);
                for(int id:new int[]{BACK,ABANDON,DECK,BAG,GUIDE})assert ui.buttons.containsKey(id);
                for(int i=0;i<=n;i++){
                    Rectangle b=ui.buttons.get(FIRST+i);
                    assert b!=null&&new Rectangle(0,0,1440,810).contains(b);
                    for(int j=0;j<i;j++)assert !b.intersects(ui.buttons.get(FIRST+j));
                }
                seen|=1<<(n-3);
            }
            if(n==6&&r.route.containerName(5).equals("保险箱")
                &&r.route.containerName(3).equals("贵族柜")&&r.route.containerName(4).equals("贵族柜"))six=r;
        }
        assert seen==15&&six!=null;
        v.r=six;v.refresh();
        var m=six.route;
        assert m.searchCost(5)==15;
        var before=RaidCodec.encode(six);
        snap("room",1440);snap("small",960);
        ui.focus=FIRST+5;snap("hot",1440);
        assert java.util.Arrays.equals(before,RaidCodec.encode(six));
        Rectangle safe=ui.buttons.get(FIRST+5);
        for(int i=0;i<3;i++){
            v.actions.get(i).run().run();
            SalvageTest.choose(six,"放弃拾取");v.refresh();
        }
        assert m.searchCost(5)==20&&m.searchCost(3)==5;
        snap("searched",1440);
        assert ui.buttons.get(FIRST)==null&&ui.buttons.get(FIRST+5).equals(safe);
        var store=RaidStoreIT.testDb().saves();
        assert store.readRaid()==null;
        store.writeRaid(0,RaidCodec.encode(six));
        ui.player="远征旅人";ui.journal=new Journal(store,ui.player);
        v.open(store);awaitForm(ui);frame(960);
        ui.key(java.awt.event.KeyEvent.VK_1);
        assert !ui.busy&&v.r.route.remaining()==0;
        ui.key(java.awt.event.KeyEvent.VK_6);awaitForm(ui);
        assert v.error.isEmpty():v.error;
        assert v.r.route.threat==20&&v.r.route.remaining()>=4;
        ui.key(java.awt.event.KeyEvent.VK_SPACE);
        snap("result",1440);
        var saved=store.readRaid();
        assert saved.revision()==2&&RaidCodec.decode(saved.payload()).route.searchedCount()==4;
        System.out.println("PASS 3-6 containers, hover, costs, hit targets, disabled slots");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
