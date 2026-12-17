package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 小地图和大地图共用地点图章。只为当前能走到的节点注册点击。 */
final class ZonePaint {
    private static final Color DEEP=c(0x081422),MINT=c(0x87efdb),DIM=c(0xb5c6cf),
        RED=c(0xff9b84),PAPER=c(0xe2d5ad),SUN=c(0xffda8e);
    private static final RaidStamp[] MARK={RaidStamp.TENT,RaidStamp.STRANGER,RaidStamp.FLAME,
        RaidStamp.LOOT,RaidStamp.SHRINE,RaidStamp.LORD,RaidStamp.GOLDEN,RaidStamp.LOCK,RaidStamp.GATE};
    final Graphics2D g;
    final RaidView v;
    final RaidZone z;
    final Art art;
    final RaidPaint p;
    ZonePaint(Graphics2D g,RaidView v,Art art){
        this.g=g;this.v=v;this.art=art;p=v.paint;z=v.r.route.zone;
    }
    private void panel(int x,int y,int w,int h,Color rim){
        var frame=cut(x,y,w,h,14);
        fill(g,grad(y,alpha(c(0x1a3142),.94),h,alpha(DEEP,.94)),frame);
        line(g,alpha(rim,.58),1.4f,frame);
    }
    int x(int i){return 155+(i%z.cols)*638/(z.cols-1);}
    int y(int i){return 633-(i/z.cols)*387/(z.rows-1);}
    private void road(int i,int j){
        boolean linked=i==z.pos||j==z.pos;
        g.setStroke(new BasicStroke(linked?3:2,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,1,new float[]{7,7},0));
        g.setColor(linked?MINT:alpha(DIM,.47));
        g.drawLine(x(i),y(i),x(j),y(j));
    }
    private void node(int i){
        int x=x(i),y=y(i);
        boolean here=i==z.pos,adjacent=z.distance(i,z.pos)==1;
        boolean hot=adjacent&&p.hit(FIRST+i,x-88,y-48,176,107);
        Color rim=here?SUN:adjacent?MINT:color(i);
        if(here||hot)glow(g,x,y,92,alpha(rim,.42));
        fill(g,DEEP,new Ellipse2D.Double(x-42,y-42,84,84));
        line(g,rim,here||hot?3:1.4f,new Ellipse2D.Double(x-41,y-41,82,82));
        Color paper=z.seen(i)?PAPER:c(0x81949c);
        fill(g,paper,new Ellipse2D.Double(x-35,y-35,70,70));
        if(here){
            var clip=g.getClip();g.clip(new Ellipse2D.Double(x-35,y-35,70,70));
            p.cover(art.selectFaces[v.r.job],x-35,y-35,70,74);g.setClip(clip);
        }else (z.seen(i)?MARK[z.sites[i]]:RaidStamp.MIST).draw(g,x,y,1.37,paper);
        String label=z.seen(i)?RaidZone.SITES[z.sites[i]]:"未知";
        if(z.visited(i)&&z.sites[i]!=8&&z.sites[i]!=0)label+=" · "+z.remaining(i);
        label=(i+1)+" "+label;
        if(here)label="你 · "+label;
        if(z.treasure==i&&z.remaining(i)>0){rim=GOLD;gem(g,x-43,y-29,11,GOLD);}
        var tag=cut(x-84,y+35,168,30,7);fill(g,DEEP,tag);line(g,alpha(rim,.7),1,tag);
        text(g,label,x,y+50,UI,17,rim);
        if(z.seen(i)&&!z.left.get(i).isEmpty())g.drawImage(art.chest,x-71,y-20,44,40,null);
        var other=z.at(i);
        if(other!=null&&(adjacent||here||other.rich())){
            var badge=cut(x+28,y-40,68,30,6);fill(g,c(0x612532),badge);line(g,RED,1,badge);
            text(g,other.rich()?"悬赏":other.name(),x+62,y-26,UI,16,BONE);
        }
    }
    private Color color(int i){return z.seen(i)?BONE:alpha(DIM,.7);}
    private void action(int n,int x,int y,int width,boolean primary){
        var a=v.actions.get(z.count()+n);
        p.button(a.run()==null?-1:FIRST+z.count()+n,a.label(),x,y,width,primary&&a.run()!=null);
    }
    void draw(){
        panel(29,99,881,617,MINT);
        Shape clip=g.getClip();
        g.clip(cut(32,102,875,611,14));
        var overlay=(Graphics2D)g.create();
        overlay.setComposite(AlphaComposite.SrcOver.derive(.31f));
        SceneCache.draw(overlay,art.maps[v.r.map],30,101,878,611);overlay.dispose();
        g.setClip(clip);
        text(g,z.name,198,147,BRUSH,39,SUN);
        text(g,"回合 "+z.turn+" / 30",475,144,UI,23,z.turn>=26?RED:BONE);
        text(g,z.phase(),718,145,KAI,24,z.turn>=21?RED:MINT);
        rect(g,alpha(DIM,.35),68,179,802,2);
        rect(g,z.turn>=21?RED:MINT,68,179,Math.min(30,z.turn)*802/30,2);
        for(int i=0;i<z.count();i++){
            if(i%z.cols!=z.cols-1)road(i,i+1);
            if(i+z.cols<z.count())road(i,i+z.cols);
        }
        for(int i=0;i<z.count();i++)node(i);
        panel(933,99,478,617,SUN);
        text(g,RaidZone.SITES[z.sites[z.pos]],1172,133,KAI,30,SUN);
        text(g,"可搜 "+z.remaining(z.pos)+" 件    ·    行囊 "+v.r.used(v.r.bag)+" / "+v.r.bagSize,1172,172,UI,18,DIM);
        action(0,1060,219,210,true);action(1,1284,219,210,false);
        var a=z.contact();
        if(a==null){
            text(g,"区 域 动 态",1172,291,KAI,24,SUN);
            for(int j=0;j<z.log.size();j++)text(g,z.log.get(j),1172,337+j*36,UI,18,BONE);
            text(g,"红签代表冒险者，靠近可决斗或交易",1172,508,UI,18,MINT);
        }else{
            var portrait=cut(965,268,82,87,9);
            clip=g.getClip();g.clip(portrait);p.cover(art.selectFaces[a.job],965,268,82,87);g.setClip(clip);
            line(g,RED,2,portrait);
            text(g,a.name()+" · "+a.style(),1218,286,KAI,24,RED);
            text(g,a.scanned?"生命 "+a.hp+" / "+a.maxHp+"  ·  "+a.value()+" 金  ·  "+RaidCards.name(a.deck[4]):"侦察后可查看生命与行囊估值",1218,326,UI,17,BONE);
            action(4,1060,395,210,true);action(6,1284,395,210,false);
            action(5,1172,455,434,false);
            action(7,1172,515,434,false);
        }
        rect(g,alpha(GOLD,.42),965,558,410,1);
        text(g,RaidZone.EVENTS[z.event]+"  ·  "+RaidZone.DETAILS[z.event],1172,586,UI,18,SUN);
        action(2,1060,639,210,false);action(3,1284,639,210,false);
        String buff=(z.haste?"疾行  ":"")+(z.stealth>0?"隐匿 "+z.stealth+"  ":"")+(z.stasis>0?"冰封 "+z.stasis:"");
        text(g,!buff.isBlank()?buff:z.turn>=26?"超时后每回合失去 3 生命":"返回主路后，本段区域将关闭",1172,687,UI,18,z.turn>=26?RED:DIM);
        
    }
}
