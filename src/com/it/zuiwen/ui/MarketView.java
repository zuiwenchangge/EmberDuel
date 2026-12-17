package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;

final class MarketView {
    private static final Color[] TIERS={BONE,c(0x90df98),c(0x79cfff),c(0xd3a0ff),c(0xffae59)};
    static Color quality(Loadout.Item item){return TIERS[item.tier()];}
    static void draw(Graphics2D g,GamePanel ui){
        Art art=ui.arena.art;
        SceneCache.draw(g,art.market,0,0,1440,810);
        Skin.sparks(g,ui.reduced?0:ui.clock,0,605);
        var shop=new Market(ui.tower);
        text(g,"狐商夜市",815,72,BRUSH,62,BONE);
        g.drawImage(art.wares[7],1140,44,60,60,null);
        text(g,ui.d.gold+" 金币",1280,73,UI,26,GOLD);
        Skin.ornament(g,1019,130,338);
        text(g,"旅途补给",748,177,KAI,29,GOLD);
        text(g,"每层补货",932,179,UI,17,Skin.SAND);
        text(g,"铁砧强化",1147,177,KAI,29,GOLD);
        text(g,"上限 +3",1323,179,UI,17,Skin.SAND);
        for(int i=0;i<8;i++){
            boolean forge=i>=5;
            int x=forge?1051:656, y=forge?213+(i-5)*152:213+i*91;
            int w=forge?338:370,h=forge?139:81;
            var o=shop.offer(i);
            boolean ready=o.blocked().isEmpty();
            int id=81+i;
            double hot=ready?ui.hot(id):0;
            if(ready)ui.buttons.put(id,new Rectangle(x,y,w,h));
            Shape box=cut(x,y,w,h,11);
            fill(g,grad(y,alpha(c(0x333040),.94),h,alpha(c(0x151522),.95)),box);
            if(hot>0)fill(g,alpha(GOLD,.17*hot),box);
            line(g,hot>.2?BONE:alpha(GOLD,ready?.68:.28),hot>.2?2:1,box);
            var item=forge?ui.d.kit.equipped(i-5):null;
            BufferedImage image=switch(i){
                case 0 -> art.items[0];case 1 -> art.items[2];case 2 -> art.wares[6];
                case 3 -> art.chest;case 4 -> art.seal;
                default -> item==null?art.wares[8]:art.treasures[item.ordinal()];
            };
            int size=62+(int)(hot*6);
            g.drawImage(image,x+46-size/2,y+41-size/2,size,size,null);
            Color tint=item==null?BONE:quality(item);
            text(g,(i+1)+"  "+o.name(),x+(forge?166:151),y+26,UI,21,tint);
            text(g,i==3?"稀有起 · 不重复":o.effect(),x+156,y+58,UI,16,Skin.SAND);
            if(forge){
                text(g,item==null?"":Loadout.SLOTS[i-5],x+289,y+26,UI,16,GOLD);
                line(g,alpha(DULL,.45),1,new Line2D.Double(x+20,y+81,x+w-20,y+81));
                g.drawImage(art.wares[8],x+30,y+91,36,36,null);
                text(g,ready?"强化":o.blocked(),x+114,y+109,UI,18,ready?BONE:Skin.SAND);
                if(item!=null&&ui.d.kit.level(item)<3)text(g,o.price()+" 金币",x+264,y+109,UI,19,GOLD);
            }else{
                boolean show=ready||o.blocked().equals("金币不足");
                if(show)text(g,o.price()+" 金币",x+309,y+(ready?40:26),UI,19,ready?GOLD:Skin.SAND);
                if(!ready)text(g,o.blocked(),x+312,y+(show?57:40),UI,16,Skin.SAND);
            }
        }
        fill(g,alpha(NIGHT,.92),cut(59,675,485,73,17));
        line(g,alpha(GOLD,.75),1.5f,cut(59,675,485,73,17));
        text(g,ui.receipt.isEmpty()?"“塔里的金币，带不出这趟旅途。”":ui.receipt,301,711,KAI,24,BONE);
        text(g,"按 1 – 8 交易   ·   强化当前穿戴的装备",844,730,UI,19,Skin.SAND);
        ui.button(g,5,1219,730,313,"返回地图  [Esc]",true,true);
    }
}
