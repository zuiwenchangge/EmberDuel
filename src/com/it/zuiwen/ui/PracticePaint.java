package com.it.zuiwen.ui;

import java.awt.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.Practice.*;

final class PracticePaint {
    private static final Color DEEP=c(0x0b1220),ICE=c(0x91e5de),SAND=c(0xffda94);
    private final Graphics2D g;
    private final RaidView v;
    private final Practice t;
    private final RaidPaint p;
    private final Art art;
    PracticePaint(Graphics2D g,RaidView v,Art art){this.g=g;this.v=v;this.art=art;t=v.practice;p=v.paint;}
    private void panel(int x,int y,int w,int h){
        var shape=cut(x,y,w,h,14);
        fill(g,grad(y,alpha(c(0x1e2231),.94),h,alpha(DEEP,.96)),shape);
        line(g,alpha(GOLD,.6),1.3f,shape);
    }
    void draw(){
        SceneCache.draw(g,art.dojo,0,0,1440,810);
        rect(g,grad(0,alpha(DEEP,.12),810,alpha(DEEP,.62)),0,0,1440,810);
        rect(g,alpha(DEEP,.9),0,0,1440,80);
        rect(g,GOLD,0,79,1440,1);
        p.button(BACK,"返回 [Esc]",112,40,170,false);
        text(g,"演武场",328,40,BRUSH,46,SAND);
        text(g,"自由试牌    ·    不消耗物品，不写入存档",650,40,UI,19,BONE);
        for(int j=0;j<3;j++)p.button(JOB+j,Raid.JOBS[j],988+j*151,40,139,j==t.job);
        for(int i=0;i<5;i++)p.button(STYLE+i,i<4?Forms.NAMES[t.job][i]+"流":"基础与辅助",125+i*186,126,172,i==t.style);
        int[] codes=t.options();
        int step=codes.length==5?185:227;
        int hover=-1;
        for(int n=0;n<codes.length;n++){
            int code=codes[n],cx=497+(2*n-codes.length+1)*step/2;
            double scale=codes.length==5?.87:1.06;
            int y=316-(int)(140*scale);
            boolean hot=p.hit(ADD+n,cx-(int)(100*scale),y,(int)(200*scale),(int)(280*scale));
            if(hot)hover=code;
            int count=java.util.Collections.frequency(t.cards,code);
            RaidCardFace.draw(g,p,code,cx,y-(hot?6:0),scale,hot,false,count==0?"点击加入":"已加入 "+count+" 张");
        }
        panel(39,481,914,80);
        if(hover<0){
            text(g,t.style==4?"基础与辅助":t.theme()+"流",146,522,KAI,27,SAND);
            RaidText.effect(g,t.style==4?"打击、防御和职业辅助牌可以补足你的构筑。":Forms.TIPS[t.job][t.style],579,521,704,60,19,true);
        }else{
            text(g,RaidCards.name(hover),146,522,KAI,25,SAND);
            RaidText.effect(g,RaidCards.desc(hover),579,521,704,60,20,true);
        }
        panel(39,577,440,198);panel(495,577,458,198);
        text(g,"练习对手",259,608,KAI,25,SAND);
        text(g,"试用遗物",724,608,KAI,25,SAND);
        for(int i=0;i<2;i++){
            int x=i==0?259:724;
            p.button(i==0?TARGET_PREV:RELIC_PREV,"‹",x-170,664,62,false);
            p.button(i==0?TARGET:RELIC,"›",x+170,664,62,false);
        }
        text(g,t.opponent(),259,663,UI,24,BONE);
        if(t.relic>=0)g.drawImage(art.relics[t.relic],613,638,52,52,null);
        text(g,t.relic<0?"不携带":RaidKit.NAMES[t.relic],t.relic<0?724:751,663,UI,23,BONE);
        text(g,t.target==0?"300 生命    ·    不反击":"敌人会正常发动攻击和技能",259,730,UI,18,ICE);
        RaidText.effect(g,t.relic<0?"切换遗物，比较同一套牌的表现":RaidKit.EFFECT[t.relic]+(t.relic==2?"（模拟携带 3000 金）":""),724,729,416,64,17,true);
        panel(979,102,426,673);
        text(g,"练习牌组",1111,143,KAI,33,SAND);
        text(g,t.cards.size()+" / 20",1314,144,NUM,25,ICE);
        rule(g,1192,175,190);
        for(int i=0;i<t.cards.size();i++){
            int x=999+i%2*198,y=188+i/2*40,code=t.cards.get(i);
            boolean hot=p.hit(REMOVE+i,x,y,190,36);
            Color grade=RaidFind.COLOR[RaidCards.grade(code)];
            fill(g,hot?c(0x643233):alpha(grade,.09),cut(x,y,190,36,6));
            text(g,""+RaidCards.cost(code),x+20,y+18,NUM,19,grade);
            text(g,RaidCards.name(code),x+95,y+18,UI,17,BONE);
            text(g,"−",x+171,y+18,UI,19,hot?BONE:grade);
        }
        if(t.cards.isEmpty())text(g,"点击左侧卡牌加入牌组",1192,330,UI,20,ICE);
        text(g,!t.notice.isEmpty()?t.notice:t.cards.size()<5?"至少加入 5 张牌":"点牌名移除   ·   切换流派可混搭",1192,595,UI,18,ICE);
        p.button(t.style==4?-1:PRESET,"套用"+t.theme()+"预设",1101,650,202,false);
        p.button(CLEAR,"清空",1301,650,150,false);
        p.button(t.cards.size()<5?-1:START,"开始训练   [Enter]",1192,722,374,true);
    }
    void report(){
        v.ui.buttons.clear();
        var f=v.r.route.fight;
        rect(g,alpha(DEEP,.71),0,0,1440,810);
        panel(315,171,810,462);
        text(g,f.hp<=0?"惜败":"训练胜利",720,244,BRUSH,53,SAND);
        text(g,Raid.JOBS[t.job]+"   ·   "+t.opponent()+"   ·   "+f.round+" 回合",720,306,UI,22,ICE);
        rule(g,720,342,343);
        String[] labels={"累计伤害","单回合最高","出牌次数","剩余生命"};
        int[] values={t.damage,t.peak,t.plays,Math.max(0,f.hp)};
        for(int i=0;i<4;i++){
            text(g,labels[i],450+i*180,398,UI,20,BONE);
            text(g,""+values[i],450+i*180,454,NUM,37,SAND);
        }
        p.button(BACK,"调整牌组 [Esc]",553,555,274,false);
        p.button(START,"再练一次 [Enter]",887,555,274,true);
    }
}
