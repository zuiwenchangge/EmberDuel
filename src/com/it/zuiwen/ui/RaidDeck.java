package com.it.zuiwen.ui;

import java.awt.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 仅展示本局实际入组的牌。战斗牌堆只取数量，不显示抽取顺序。 */
final class RaidDeck {
    private static final Color NIGHT=c(0x08111f),ICE=c(0x92ebed);
    private static String source(RaidItem item){
        return item.initial?"初始牌":item.physical?"实体牌":"临时牌";
    }
    static void draw(Graphics2D g,RaidView v,Art art){
        var r=v.r;
        var p=v.paint;
        var cards=r.deck;
        int n=cards.size();
        SceneCache.draw(g,v.battle()||v.spoils()?art.stages[r.map]:art.maps[r.map],0,0,1440,810);
        rect(g,grad(0,alpha(NIGHT,.76),810,alpha(NIGHT,.88)),0,0,1440,810);
        rect(g,grad(0,c(0x1d3846),91,NIGHT),0,0,1440,91);
        rect(g,alpha(GOLD,.68),0,90,1440,1);
        icon(g,"book",66,46,1.4,ICE);
        text(g,"本局牌组",178,45,KAI,35,GOLD);
        text(g,n+" / 20 张",314,46,UI,21,BONE);
        p.button(DECK,v.deckIndex<0?"关闭 [Esc]":"关闭牌组 [D]",1300,46,190,false);
        if(v.battle()){
            var f=r.route.fight;
            String[] piles={"手牌  "+f.hand.size(),"抽牌堆  "+f.draw.size(),
                    "弃牌堆  "+f.discard.size(),"已移出  "+f.exhaust.size()};
            for(int i=0;i<piles.length;i++){
                int x=519+i*165;
                if(i>0)gem(g,x-83,46,4,GOLD);
                text(g,piles[i],x,46,UI,21,i==0?ICE:BONE);
            }
        }else text(g,Raid.MAPS[r.map]+"    ·    "+(r.route.floor==0?"入口":"第 "+r.route.floor+" 层"),720,46,KAI,25,BONE);
        if(v.deckIndex>=0){
            detail(g,v,cards.get(v.deckIndex));
            return;
        }
        // 最多两行，按总张数等分。每个实例保留独立的详情入口。
        int columns=n<=6?n:(n+1)/2;
        int pitch=Math.min(234,1350/Math.max(1,columns));
        double scale=Math.min(n<=6?1.3:1.04,(pitch-17)/200.);
        int w=(int)Math.round(200*scale),h=(int)Math.round(280*scale);
        int initial=0,physical=0;
        for(int i=0;i<n;i++){
            var item=cards.get(i);
            if(item.initial)initial++;
            else if(item.physical)physical++;
            int row=i/columns,count=Math.min(columns,n-row*columns);
            int x=720+(2*(i%columns)-count+1)*pitch/2;
            int y=416-h/2+(n<=6?0:(2*row-1)*(h+25)/2);
            boolean hot=p.hit(DECK_CARD+i,x-w/2,y,w,h);
            RaidCardFace.draw(g,p,item.code,x,y-(hot?7:0),scale,hot,item.foil,source(item));
        }
        if(n==0)text(g,"牌组为空",720,416,KAI,33,BONE);
        footer(g);
        text(g,"初始牌  "+initial+"     ·     实体牌  "+physical+"     ·     临时牌  "+(n-initial-physical),275,775,UI,19,BONE);
        text(g,"点击卡牌查看完整效果",720,775,UI,20,ICE);
        text(g,"D  打开或关闭牌组",1285,775,UI,18,BONE);
    }
    private static void footer(Graphics2D g){
        rect(g,alpha(NIGHT,.88),0,740,1440,70);
        rect(g,alpha(GOLD,.48),0,740,1440,1);
    }
    private static void detail(Graphics2D g,RaidView v,RaidItem card){
        var p=v.paint;
        glow(g,443,415,380,alpha(ICE,.19));
        RaidCardFace.draw(g,p,card.code,443,150,1.91,true,card.foil,source(card));
        var panel=cut(712,220,574,392,20);
        fill(g,alpha(NIGHT,.87),panel);
        line(g,alpha(GOLD,.64),1.5f,panel);
        text(g,RaidCards.name(card.code),999,284,KAI,41,GOLD);
        String cost=card.code%100==29?"无法打出":RaidCards.cost(card.code)+" 费";
        text(g,card.profession()+"   ·   "+cost+"   ·   "+source(card),999,346,UI,22,ICE);
        rule(g,999,393,219);
        RaidText.effect(g,card.effect(),999,490,490,158,26,true);
        footer(g);
        p.button(BACK,"返回总览 [Esc]",155,775,206,false);
        p.button(PREV,"上一张",548,775,128,false);
        text(g,(v.deckIndex+1)+" / "+v.r.deck.size(),720,775,UI,21,GOLD);
        p.button(NEXT,"下一张",892,775,128,false);
        text(g,"←  →  或滚轮切换",1260,775,UI,18,BONE);
    }
}
