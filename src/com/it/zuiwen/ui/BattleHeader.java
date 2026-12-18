package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 战斗和搜寻共用顶栏。两翼透出场景，中央徽记沿用所在章节的色调。 */
final class BattleHeader {
    private static final Color INK=c(0x0c0b1b),PALE=c(0xffe7a7),ROSE=c(0xff9b87);
    private static final Color[] TONE={c(0x723643),c(0x29516e),c(0x543361)};
    private static final Color[] JEWEL={c(0xff965c),c(0x86ecff),c(0xe3aeff)};
    private static final int Y=33;

    static void draw(Graphics2D g,RaidView v,Raid r,RaidFight f,Art art){
        String place=v.practice!=null?"演武场":f.rival==null?location(r):r.route.zone.name+"  ·  决斗";
        bar(g,v,r,art,f.hp,place,"第 "+f.round+" 回合");
        action(g,v,DECK,958,134,"牌组 "+r.deck.size(),"D");
        divider(g,1036);
        action(g,v,BACK,1107,120,v.practice==null?"返回":"配牌","Esc");
        divider(g,1178);
        action(g,v,GUIDE,1246,112,"手记","H");
        divider(g,1312);
        action(g,v,ABANDON,1371,102,v.practice==null?"放弃":"重来","");
    }
    private static String location(Raid r){
        return Raid.MAPS[r.map]+"  ·  第 "+r.route.floor+" 层";
    }
    static void search(Graphics2D g,RaidView v,Raid r,Art art){
        var m=r.route;
        String progress=m.remaining()>0?"搜寻结果":"已搜 "+m.searchedCount()+" / "+(v.actions.size()-1);
        bar(g,v,r,art,r.hp,location(r),progress);
        action(g,v,DECK,938,126,"牌组 "+r.deck.size(),"D");
        divider(g,1004);
        action(g,v,BAG,1058,102,"行囊","I");
        divider(g,1112);
        action(g,v,BACK,1166,102,"返回","Esc");
        divider(g,1220);
        action(g,v,GUIDE,1274,102,"玩法","H");
        divider(g,1328);
        action(g,v,ABANDON,1382,102,"放弃","");
    }
    private static void bar(Graphics2D g,RaidView v,Raid r,Art art,int hp,String place,String status){
        rect(g,new LinearGradientPaint(0,0,0,99,new float[]{0,.47f,.73f,1},
                new Color[]{alpha(INK,.94),alpha(INK,.79),alpha(INK,.36),alpha(INK,0)}),0,0,1440,99);
        for(int side:new int[]{-1,1}){
            var q=(Graphics2D)g.create();
            q.translate(720,0);q.scale(side,1);
            rect(q,new GradientPaint(145,0,alpha(GOLD,.84),706,0,alpha(GOLD,0)),145,63,575,1);
            fill(q,alpha(GOLD,.63),poly(143,59,248,63,143,65));
            gem(q,213,63,4,PALE);
            q.dispose();
        }
        crest(g,r,place,status);
        portrait(g,v,art,r.job);
        icon(g,"heart",100,Y,1.05,ROSE);
        fitted(g,hp+" / "+r.maxHp,175,98,22,ROSE);
        divider(g,242);
        if(v.practice!=null){
            fitted(g,"伤害 "+v.practice.damage,309,114,19,PALE);
            divider(g,378);
            fitted(g,"单回合最高 "+v.practice.peak,467,162,18,c(0x91e5de));
            return;
        }
        coin(g,266);
        fitted(g,""+r.gold,322,78,22,PALE);
        divider(g,372);
        var route=r.route;
        Color danger=route.threat>=60?ROSE:route.threat>=20?GOLD:c(0xc2d2e5);
        flame(g,396,danger);
        fitted(g,"威胁 "+route.threat+" · "+route.danger(),486,136,18,danger);
    }
    private static void fitted(Graphics2D g,String s,int x,int width,int size,Color color){
        while(size>12&&g.getFontMetrics(font(UI,size)).stringWidth(s)>width)size--;
        text(g,s,x,Y,UI,size,color);
    }
    private static void divider(Graphics2D g,int x){
        fill(g,alpha(GOLD,.52),poly(x,Y-18,x+1,Y,x,Y+18,x-1,Y));
        gem(g,x,Y,3,GOLD);
    }
    private static void portrait(Graphics2D g,RaidView v,Art art,int job){
        var rim=new Ellipse2D.Double(17,5,56,56);
        line(g,INK,8,rim);
        var clip=g.getClip();
        g.clip(rim);v.paint.cover(art.selectFaces[job],17,5,56,56);g.setClip(clip);
        line(g,grad(5,PALE,56,c(0xbb7949)),2.3f,rim);
        line(g,alpha(GOLD,.65),1,new Arc2D.Double(13,1,64,64,200,140,Arc2D.OPEN));
        gem(g,45,62,6,INK);gem(g,45,62,4,GOLD);
    }
    private static void coin(Graphics2D g,int x){
        var edge=new Ellipse2D.Double(x-13,Y-13,26,26);
        line(g,INK,5,edge);
        fill(g,grad(Y-13,c(0xffe587),26,c(0xb56525)),edge);
        line(g,PALE,1.6f,edge);
        var core=new Ellipse2D.Double(x-9,Y-9,18,18);
        fill(g,c(0xa45428),core);line(g,c(0xffcd5e),1.4f,core);
        gem(g,x,Y,7,c(0xffdb6e));
    }
    private static void flame(Graphics2D g,int x,Color color){
        var q=(Graphics2D)g.create();q.translate(x,Y);
        var p=new Path2D.Double();
        p.moveTo(-2,-15);p.curveTo(9,-10,2,-4,9,-5);
        p.curveTo(16,4,9,13,0,14);p.curveTo(-10,14,-15,4,-7,-6);
        p.lineTo(-6,0);p.quadTo(1,-6,-2,-15);
        fill(q,grad(-15,color,29,alpha(color,.55)),p);
        fill(q,INK,poly(1,-5,6,6,0,12,-5,6));
        gem(q,0,6,3,color);q.dispose();
    }
    private static void crest(Graphics2D g,Raid r,String place,String round){
        var q=(Graphics2D)g.create();
        q.translate(720,0);
        var shield=new Path2D.Double();
        shield.moveTo(-167,-4);shield.lineTo(-138,52);
        shield.quadTo(-131,68,-102,71);shield.quadTo(-26,78,0,91);
        shield.quadTo(26,78,102,71);shield.quadTo(131,68,138,52);
        shield.lineTo(167,-4);
        line(q,alpha(INK,.7),7,shield);
        fill(q,grad(0,INK,89,TONE[r.map]),shield);
        line(q,grad(0,alpha(GOLD,.2),86,PALE),1.8f,shield);
        int space=g.getFontMetrics(font(KAI,28)).stringWidth(round)/2+9;
        for(int side:new int[]{-1,1}){
            q.scale(side,1);
            fill(q,alpha(GOLD,.8),poly(157,0,131,51,125,57,134,42));
            fill(q,GOLD,poly(132,54,127,65,109,66,122,62));
            gem(q,117,26,4,GOLD);
            if(space<102)rect(q,new GradientPaint(space,0,alpha(GOLD,.18),103,0,GOLD),space,54,103-space,1);
            gem(q,103,54,4,PALE);
            q.scale(side,1);
        }
        text(q,place,0,21,UI,19,GOLD);
        text(q,round,0,53,KAI,28,BONE);
        glow(q,0,88,24,alpha(JEWEL[r.map],.55));
        gem(q,0,88,10,GOLD);gem(q,0,88,8,INK);gem(q,0,88,6,JEWEL[r.map]);
        q.dispose();
    }
    private static void action(Graphics2D g,RaidView v,int id,int x,int width,String label,String key){
        boolean hot=v.paint.hit(id,x-width/2,6,width,54)&&v.motion==null;
        Color ink=id==ABANDON?ROSE:hot?PALE:GOLD;
        if(hot){
            glow(g,x,Y,65,alpha(ink,.24));
            rect(g,ink,x-width/2+7,62,width-14,2);
            if(!key.isEmpty()){
                fill(g,alpha(INK,.94),cut(x-28,70,56,29,7));
                text(g,key,x,84,UI,17,PALE);
            }
        }
        var q=(Graphics2D)g.create();
        q.translate(x-(id==DECK?42:28),Y);
        switch(id){
            case DECK -> {
                q.rotate(-.3);line(q,ink,1.7f,cut(-13,-13,18,25,3));q.rotate(.3);
                var top=cut(-6,-12,19,27,3);
                fill(q,c(0x323052),top);line(q,ink,1.8f,top);
                gem(q,3,1,5,PALE);
            }
            case BAG -> {
                line(q,ink,2,new RoundRectangle2D.Double(-11,-9,22,21,6,6));
                line(q,ink,2,new Arc2D.Double(-6,-14,12,10,0,180,Arc2D.OPEN));
                line(q,ink,2,new Line2D.Double(-10,0,10,0));gem(q,0,1,4,ink);
            }
            case BACK -> {
                q.setColor(ink);q.setStroke(new BasicStroke(2.8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                q.draw(new QuadCurve2D.Double(12,9,12,-5,-9,-5));
                fill(q,ink,poly(-14,-5,-3,-14,-5,-5,-3,4));
            }
            case GUIDE -> icon(q,"book",0,0,.98,ink);
            case ABANDON -> {
                line(q,ink,2,new Line2D.Double(-8,-12,-8,13));
                fill(q,ink,poly(-6,-11,11,-8,6,-2,11,5,-6,2));
            }
        }
        q.dispose();
        text(g,label,x+17,Y,UI,20,hot?ink:BONE);
    }
}
