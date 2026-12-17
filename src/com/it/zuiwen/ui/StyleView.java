package com.it.zuiwen.ui;

import java.awt.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.Loadout.*;

final class StyleView {
    static Color tint(Style style){
        return switch(style){
            case SUNDER -> c(0xff9277);
            case BULWARK -> c(0xffcd71);
            case TOXIN -> c(0xadf46b);
            case SHADE -> c(0xdfa5ff);
            case BLAZE -> c(0xffaf53);
            case RIME -> c(0x80ecff);
            default -> GOLD;
        };
    }
    static void draw(Graphics2D g,GamePanel ui,boolean editable){
        var kit=ui.d.kit;
        Art art=ui.arena.art;
        SceneCache.draw(g,art.climb,0,0,1440,810);
        rect(g,alpha(c(0x090e18),.84),0,0,1440,810);
        Skin.sparks(g,ui.reduced?0:ui.clock,0,1440);
        text(g,"元素觉醒",720,61,BRUSH,61,BONE);
        text(g,kit.job.title+"   /   "+kit.style().title+"流派",207,65,KAI,26,GOLD);
        text(g,editable?"选择流派替换两张技能牌，普攻保留":"战斗中仅可查看，回到地图后可切换流派",720,133,UI,20,Skin.SAND);
        for(int i=0;i<2;i++){
            int x=106+630*i,id=93+i;
            Style style=Style.of(kit.job,i);
            boolean active=kit.style()==style;
            Color tint=tint(style);
            double hover=ui.hot(id);
            int y=180-(ui.reduced?0:(int)(6*hover));
            Shape box=cut(x,y,596,469,24);
            glow(g,x+298,y+174,350,alpha(tint,.16+hover*.13));
            fill(g,grad(y,c(0x22202c),469,c(0x0d121b)),box);
            Shape clip=g.getClip();g.clip(box);
            g.drawImage(art.ability(style.strike),x,y-29,596,299,null);
            rect(g,grad(y+57,alpha(NIGHT,0),154,c(0x14131a)),x,y+57,596,213);
            rect(g,grad(y+219,c(0x14131a),250,c(0x0c131d)),x,y+219,596,250);
            g.setClip(clip);
            line(g,hover>.2?BONE:active?tint:alpha(tint,.62),active?3:1.5f,box);
            line(g,alpha(tint,.50),1,cut(x+7,y+7,582,455,21));
            text(g,style.title,x+298,y+163,BRUSH,59,BONE);
            text(g,style.rule,x+298,y+219,UI,20,tint);
            text(g,style.combo,x+298,y+255,UI,18,Skin.SAND);
            Skin.ornament(g,x+298,y+288,220);
            for(int k=0;k<2;k++){
                int yy=y+308+k*71;
                var s=k==0?style.strike:style.restore;
                Shape tile=cut(x+36,yy,112,57,7);
                g.clip(tile);g.drawImage(art.ability(s),x+36,yy,112,57,null);g.setClip(clip);
                line(g,alpha(tint,.7),1,tile);
                g.setFont(font(KAI,22));g.setColor(BONE);
                g.drawString((k==0?"2   ":"3   ")+s.title,x+170,yy+21);
                g.setFont(font(UI,18));g.setColor(Skin.SAND);g.drawString(s.description,x+170,yy+50);
            }
            String label=active?"已觉醒":editable?(i+1)+"   选择":"未携带";
            Shape tag=cut(x+436,y+23,130,41,8);
            fill(g,alpha(NIGHT,.93),tag);line(g,tint,1.4f,tag);text(g,label,x+501,y+43,UI,20,active?tint:BONE);
            if(editable&&!active)ui.buttons.put(id,new Rectangle(x,y,596,469));
        }
        ui.button(g,5,1242,64,268,"返回  [Esc]",false,true);
        boolean base=kit.style()==Style.BASE;
        if(editable&&!base)ui.button(g,95,720,715,367,"3   恢复常规流派",true,true);
        else text(g,editable?"当前使用常规技能":"战斗结束后可在地图上更换流派",720,715,KAI,24,GOLD);
        text(g,"常规技能    "+kit.standard(1).title+"   /   "+kit.standard(2).title+"      ·      技能消耗 10 生命与 10 蓝量",720,774,UI,18,Skin.SAND);
    }
}
