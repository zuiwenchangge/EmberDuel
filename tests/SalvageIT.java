package com.it.zuiwen.ui;
import java.util.*;
import java.awt.event.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class SalvageIT {
    static void action(int id){
        ui.activate(id);awaitForm(ui);frame(1440);
        assert ui.raid.error.isEmpty():ui.raid.error;
    }
    static void mouse(int event,int x,int y){
        ui.dispatchEvent(new MouseEvent(ui,event,0,InputEvent.BUTTON1_DOWN_MASK,x,y,1,false,MouseEvent.BUTTON1));
    }
    static void run()throws Exception{
        var db=RaidStoreIT.testDb();
        ui=new GamePanel(new Random(7),db);
        ui.player="远征旅人";ui.journal=new Journal(db.saves(),ui.player);
        ui.showScreen(GamePanel.Screen.JOBS);
        var model=SalvageTest.expedition(20);
        model.safeSize=4;
        model.bag.add(RaidFind.treasure(5,0));
        model.bag.add(RaidFind.treasure(2,0));
        model.bag.add(new RaidItem(18,true));
        model.bag.add(RaidFind.treasure(3,2));
        model.bag.add(RaidFind.treasure(1,0));
        db.saves().readRaid();
        db.saves().writeRaid(0,RaidCodec.encode(model));
        action(OPEN);
        snap("salvage-room",1440);
        action(FIRST+2);
        var v=ui.raid;
        assert v.salvage.scanning();
        ui.tick(490);snap("salvage-scan",1440);
        action(FIRST);
        assert v.r.bag.size()==5;
        ui.key(KeyEvent.VK_SPACE);
        assert !v.salvage.scanning();
        snap("salvage-found",1440);
        action(BAG);
        assert v.group.equals("整理");
        var grid=v.salvage;
        var a=grid.cell(false,v.r.bag.get(0).cell-1);
        var b=grid.cell(true,0);
        mouse(MouseEvent.MOUSE_PRESSED,a.x+25,a.y+25);
        mouse(MouseEvent.MOUSE_DRAGGED,b.x+25,b.y+25);
        mouse(MouseEvent.MOUSE_RELEASED,b.x+25,b.y+25);awaitForm(ui);
        assert v.r.safe.size()==1&&v.r.safe.get(0).id==model.bag.get(0).id;
        snap("salvage-bag",1440);
        action(BACK);action(BACK);action(OPEN);
        assert v.r.safe.size()==1&&v.r.route.remaining()>=2;
        action(BAG);action(FIRST);
        assert v.r.safe.size()==1;
        for(int size:new int[]{6,12,16,20,25,30}){
            v.r.bagSize=size;v.r.bag.clear();
            for(int i=0;i<size;i++)v.r.bag.add(new RaidItem(2,true));
            v.refresh();frame(960);
            assert grid.cell(false,size-1).getMaxY()<725;
        }
        rareDrops();
        System.out.println("SalvageIT OK");
    }
    private static void rareDrops()throws Exception{
        var v=ui.raid;
        boolean[] seen=new boolean[7];
        for(int seed=0;seed<5000;seed++){
            var r=SalvageTest.expedition(seed);
            SalvageTest.choose(r,"3 · 贵族柜");
            int best=0;
            for(int i=0;i<r.route.remaining();i++)best=Math.max(best,RaidFind.tier(r.route.find(i)));
            if(best<4||seen[best])continue;
            v.r=r;v.inventory=false;v.group="";v.salvage.begin();v.refresh();
            for(int t=0;t<50&&v.salvage.scanning();t++)ui.tick(90);
            assert !v.salvage.scanning()&&RaidFind.tier(r.route.find(v.salvage.pick))==best;
            snap("salvage-tier-"+best,960);
            var samples=RaidFind.cue(best).samples;
            int nonzero=0;
            for(float sample:samples)if(Math.abs(sample)>.01f)nonzero++;
            assert nonzero>1000;
            seen[best]=true;
            if(seen[4]&&seen[5]&&seen[6])return;
        }
        throw new AssertionError("未覆盖三种高品质展示");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
