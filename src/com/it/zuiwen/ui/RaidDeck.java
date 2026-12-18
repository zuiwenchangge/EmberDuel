package com.it.zuiwen.ui;

import java.awt.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 整副牌组保留实例来源，战斗牌堆只展示当前牌号及强化效果。 */
final class RaidDeck {
    private static final Color NIGHT=c(0x08111f),ICE=c(0x92ebed);
    private static String source(RaidItem item){
        return item.initial?"初始牌":item.physical?"实体牌":"临时牌";
    }
    static void draw(Graphics2D g,RaidView v,Art art){
        var r=v.r;
        var p=v.paint;
        boolean full=v.deckSource==DECK,draw=v.deckSource==DRAW_PILE;
        String title=full?"本局牌组":draw?"抽牌堆":"弃牌堆";
        int n=v.deckCount();
        SceneCache.draw(g,v.practice!=null?art.dojo:v.battle()||v.spoils()?art.stages[r.map]:art.maps[r.map],0,0,1440,810);
        rect(g,grad(0,alpha(NIGHT,.76),810,alpha(NIGHT,.88)),0,0,1440,810);
        rect(g,grad(0,c(0x1d3846),91,NIGHT),0,0,1440,91);
        rect(g,alpha(GOLD,.68),0,90,1440,1);
        icon(g,"book",66,46,1.4,ICE);
        text(g,title,178,45,KAI,35,GOLD);
        text(g,n+(full?" / 20 张":" 张"),314,46,UI,21,BONE);
        p.button(DECK,v.deckIndex<0?"关闭 [Esc]":"关闭 [D]",1300,46,190,false);
        if(v.battle()){
            var f=r.route.fight;
            String[] piles={"手牌  "+f.hand.size(),"抽牌堆  "+f.draw.size(),
                    "弃牌堆  "+f.discard.size(),"已移出  "+f.exhaust.size()};
            for(int i=0;i<piles.length;i++){
                int x=519+i*165;
                if(i>0)gem(g,x-83,46,4,GOLD);
                text(g,piles[i],x,46,UI,21,i==(full?0:draw?1:2)?ICE:BONE);
            }
        }else text(g,Raid.MAPS[r.map]+"    ·    "+(r.route.floor==0?"入口":"第 "+r.route.floor+" 层"),720,46,KAI,25,BONE);
        if(v.deckIndex>=0){
            var item=full?r.deck.get(v.deckIndex):null;
            detail(g,v,full?item.code:v.pileCards.get(v.deckIndex),full?source(item):title,full&&item.foil);
            return;
        }
        // 最多两行，按总张数等分。每个实例保留独立的详情入口。
        int columns=n<=6?n:(n+1)/2;
        int pitch=Math.min(234,1350/Math.max(1,columns));
        double scale=Math.min(n<=6?1.3:1.04,(pitch-17)/200.);
        int w=(int)Math.round(200*scale),h=(int)Math.round(280*scale);
        int initial=0,physical=0;
        for(int i=0;i<n;i++){
            var item=full?r.deck.get(i):null;
            if(full&&item.initial)initial++;
            else if(full&&item.physical)physical++;
            int row=i/columns,count=Math.min(columns,n-row*columns);
            int x=720+(2*(i%columns)-count+1)*pitch/2;
            int y=416-h/2+(n<=6?0:(2*row-1)*(h+25)/2);
            boolean hot=p.hit(DECK_CARD+i,x-w/2,y,w,h);
            RaidCardFace.draw(g,p,full?item.code:v.pileCards.get(i),x,y-(hot?7:0),scale,hot,full&&item.foil,full?source(item):title);
        }
        if(n==0){
            icon(g,"book",720,355,2.2,ICE);
            text(g,title+"为空",720,416,KAI,33,BONE);
            if(!full)text(g,draw?"下次抽牌时，弃牌将洗回抽牌堆":"打出的普通牌和回合结束时的剩余手牌会放在这里",720,472,UI,20,ICE);
        }
        footer(g);
        text(g,full?"初始牌  "+initial+"     ·     实体牌  "+physical+"     ·     临时牌  "+(n-initial-physical):
                draw?"按费用排序，不代表抽取顺序":"最近弃掉的牌排在前面",275,775,UI,19,BONE);
        if(n>0)text(g,"点击卡牌查看完整效果",720,775,UI,20,ICE);
        p.button(BACK,"返回 [Esc]",1285,775,190,false);
    }
    private static void footer(Graphics2D g){
        rect(g,alpha(NIGHT,.88),0,740,1440,70);
        rect(g,alpha(GOLD,.48),0,740,1440,1);
    }
    private static void detail(Graphics2D g,RaidView v,int code,String source,boolean foil){
        var p=v.paint;
        glow(g,443,415,380,alpha(ICE,.19));
        RaidCardFace.draw(g,p,code,443,150,1.91,true,foil,source);
        var panel=cut(712,220,574,392,20);
        fill(g,alpha(NIGHT,.87),panel);
        line(g,alpha(GOLD,.64),1.5f,panel);
        text(g,RaidCards.name(code),999,284,KAI,41,GOLD);
        String cost=code%100==29?"无法打出":RaidCards.cost(code)+" 费";
        int job=RaidCards.job(code);
        text(g,(job<0?"通用":Raid.JOBS[job])+"   ·   "+cost+"   ·   "+source,999,346,UI,22,ICE);
        rule(g,999,393,219);
        RaidText.effect(g,RaidCards.desc(code),999,490,490,158,26,true);
        footer(g);
        p.button(BACK,"返回总览 [Esc]",155,775,206,false);
        p.button(PREV,"上一张",548,775,128,false);
        text(g,(v.deckIndex+1)+" / "+v.deckCount(),720,775,UI,21,GOLD);
        p.button(NEXT,"下一张",892,775,128,false);
        text(g,"←  →  或滚轮切换",1260,775,UI,18,BONE);
    }
}
