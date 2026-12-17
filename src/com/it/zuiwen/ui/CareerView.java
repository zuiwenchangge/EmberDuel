package com.it.zuiwen.ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import static com.it.zuiwen.db.Career.*;
import static com.it.zuiwen.ui.Ink.*;

/** 同一张战绩页同时提供个人概览、榜单、徽章和逐场记录。 */
final class CareerView {
    private static final Color JADE=c(0x8be6ce),RED=c(0xff946c),INK=c(0x0a101b);
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("yyyy.MM.dd");
    private static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("HH:mm:ss");
    private final GamePanel ui;
    private final Art art;
    int tab,board,history;
    Page page;
    CareerView(GamePanel ui){this.ui=ui;art=ui.arena.art;}
    int index(){return tab==0?board:history;}
    long pages(){return Math.max(1,((tab==0?page.players():page.battles())+PAGE-1)/PAGE);}
    private void label(Graphics2D g,String s,int x,int y,int width,int size,Color color){
        while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(s)>width)size--;
        text(g,s,x,y,UI,size,color);
    }
    void draw(Graphics2D g){
        SceneCache.draw(g,art.climb,0,0,1440,810);
        rect(g,grad(0,alpha(INK,.72),680,alpha(INK,.94)),0,0,1440,810);
        Skin.sparks(g,ui.reduced?0:ui.clock,0,1410);
        icon(g,"crest",90,87,1.65,GOLD);
        text(g,"旅人战绩",255,84,BRUSH,57,BONE);
        Skin.ornament(g,228,133,156);
        String[] tabs={"排行榜","成就","历史战绩"};
        for(int i=0;i<3;i++)ui.button(g,69+i,589+i*310,90,260,(i+1)+"   "+tabs[i],tab==i,!ui.busy);
        if(page==null){
            icon(g,"book",720,333,2.6,GOLD);
            text(g,ui.busy?"正在查阅战绩…":ui.message,720,432,UI,24,BONE);
            if(!ui.busy)ui.button(g,74,720,525,265,"重试",true,true);
        }else{
            summary(g);
            if(tab==0)ranking(g);
            else if(tab==1)badges(g);
            else battles(g);
            ui.button(g,74,601,747,148,"刷新",false,true);
            if(tab!=1){
                ui.button(g,72,817,747,172,"上一页",false,index()>0);
                text(g,(index()+1)+" / "+pages(),1042,747,NUM,23,BONE);
                ui.button(g,73,1262,747,172,"下一页",false,index()+1<pages());
            }else text(g,"成就永久保留，所有职业共享",1012,747,UI,20,Skin.SAND);
        }
        ui.button(g,75,158,747,194,"返回  [Esc]",true,!ui.busy);
        ui.button(g,CatalogView.OPEN,389,747,207,"旅人典藏 [G]",false,!ui.busy);
    }

    private void summary(Graphics2D g){
        var s=page.stats();
        Shape border=cut(61,173,335,513,22);
        Shape old=g.getClip();g.clip(border);
        g.drawImage(art.climb,-724,173,1120,630,null);
        rect(g,grad(173,alpha(INK,.12),247,INK),61,173,335,513);
        glow(g,228,283,152,alpha(GOLD,.19));
        g.setClip(old);
        line(g,GOLD,1.6f,border);line(g,alpha(GOLD,.45),1,cut(68,180,321,499,16));
        Shape seal=cut(180,233,96,96,29);
        fill(g,alpha(INK,.88),seal);line(g,GOLD,1.8f,seal);
        icon(g,"crown",228,282,2.18,GOLD);
        label(g,ui.player,228,366,290,27,BONE);
        text(g,page.rank()==0?"暂未上榜":(ui.local?"本机第 ":"全服第 ")+page.rank()+" 名",228,411,UI,21,JADE);
        Skin.ornament(g,228,451,119);
        String[] names={"单局最高","累计胜场","击败首领","解锁成就"};
        String[] values={""+s.best(),""+s.total(),""+s.bosses(),page.earned().size()+" / "+Badge.values().length};
        for(int i=0;i<4;i++){
            text(g,names[i],157,492+i*47,UI,19,Skin.SAND);
            label(g,values[i],300,492+i*47,137,22,GOLD);
        }
    }
    private void headers(Graphics2D g,String[] labels,int[] x,String description){
        text(g,description,905,169,UI,19,Skin.SAND);
        for(int i=0;i<labels.length;i++)text(g,labels[i],x[i],224,UI,19,GOLD);
        rect(g,alpha(GOLD,.5),444,251,920,1);
    }
    private int row(Graphics2D g,int index,boolean mine){
        int y=291+71*index;
        Shape bar=cut(443,y-31,924,62,10);
        fill(g,mine?alpha(c(0x19413e),.86):alpha(c(0x202534),index%2==0?.83:.45),bar);
        if(mine)line(g,JADE,1.2f,bar);
        return y;
    }
    private void empty(Graphics2D g,String title,String hint){
        icon(g,"book",905,384,2.25,DULL);
        text(g,title,905,462,KAI,32,BONE);text(g,hint,905,518,UI,19,Skin.SAND);
    }
    private void ranking(Graphics2D g){
        int[] x={514,737,969,1136,1293};
        headers(g,new String[]{"名次","旅人","单局最高","累计胜场","击败首领"},x,
                "按单局最高胜场排名   ·   同分并列   ·   "+page.players()+" 位旅人上榜");
        if(page.board().isEmpty())empty(g,"静候首位登榜者","赢得一场战斗即可上榜");
        int i=0;
        for(Rank r:page.board()){
            int y=row(g,i++,r.self());
            Color color=r.self()?JADE:r.position()==1?GOLD:BONE;
            if(r.position()<=3){
                Color medal=r.position()==1?GOLD:r.position()==2?c(0xc3d9e5):c(0xf8a578);
                icon(g,"crown",489,y,1,medal);
                text(g,""+r.position(),534,y,NUM,27,medal);
            }else label(g,""+r.position(),x[0],y,109,21,color);
            label(g,r.name()+(r.self()?"  (我)":""),x[1],y,302,21,color);
            label(g,""+r.best(),x[2],y,140,24,GOLD);
            label(g,""+r.total(),x[3],y,144,20,BONE);
            label(g,""+r.bosses(),x[4],y,120,20,BONE);
        }
    }
    private void badges(Graphics2D g){
        for(Badge badge:Badge.values()){
            int i=badge.ordinal(),x=443+313*(i%3),y=160+180*(i/3);
            var date=page.earned().get(badge);
            boolean won=date!=null;
            Color tint=won?GOLD:c(0x909bab);
            Shape card=cut(x,y,298,166,14);
            fill(g,grad(y,won?c(0x40302b):c(0x212834),166,c(0x10151e)),card);
            line(g,alpha(tint,won?.85:.4),1.5f,card);
            if(won)glow(g,x+51,y+48,75,alpha(GOLD,.26));
            g.drawImage(art.treasures[badge.art],x+16,y+13,68,68,null);
            if(!won)rect(g,alpha(INK,.45),x+16,y+13,68,68);
            text(g,badge.title,x+181,y+33,KAI,25,won?BONE:tint);
            text(g,won?"已解锁":"未解锁",x+181,y+67,UI,16,won?JADE:tint);
            text(g,badge.hint,x+149,y+102,UI,18,BONE);
            long n=Math.min(badge.value(page.stats()),badge.goal);
            rect(g,alpha(tint,.21),x+24,y+137,119,6);
            rect(g,won?GOLD:JADE,x+24,y+137,(int)(119*n/badge.goal),6);
            text(g,won?date.format(DATE):n+" / "+badge.goal,x+219,y+139,UI,16,tint);
        }
    }
    private void battles(Graphics2D g){
        int[] x={526,655,794,953,1085,1212,1316};
        headers(g,new String[]{"时间","职业","塔 / 层","对手","回合","剩余生命","胜负"},x,
                "最近结算在前   ·   同局同层的相同结果只记一次   ·   共 "+page.battles()+" 场");
        if(page.history().isEmpty())empty(g,"尚无战斗记录","完成一场战斗后，在这里查看胜负详情");
        int i=0;
        for(History h:page.history()){
            int y=row(g,i++,false);
            var b=h.battle();
            text(g,h.time().format(DATE),x[0],y-12,UI,17,BONE);
            text(g,h.time().format(TIME),x[0],y+12,UI,15,Skin.SAND);
            var job=Loadout.Job.valueOf(h.job());
            Shape old=g.getClip();g.clip(cut(603,y-23,46,46,8));
            g.drawImage(art.avatars[job.ordinal()],603,y-23,46,46,null);g.setClip(old);
            text(g,job.title,680,y,UI,18,BONE);
            int level=b.number()-1;
            label(g,(1+level/Tower.FLOORS)+" / "+(1+level%Tower.FLOORS),x[2],y,124,19,BONE);
            text(g,b.foe(),x[3],y,UI,19,level%10==9?GOLD:BONE);
            label(g,""+b.rounds(),x[4],y,78,19,BONE);
            label(g,b.hp()+" / "+b.maxHP(),x[5],y,140,18,Skin.SAND);
            text(g,b.won()?"胜利":"战败",x[6],y,KAI,24,b.won()?JADE:RED);
        }
    }
}
