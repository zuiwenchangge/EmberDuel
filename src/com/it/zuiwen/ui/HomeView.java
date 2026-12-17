package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.font.FontRenderContext;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;

/** 登录后的港口。存档只读预览，点击继续时才恢复旅途。 */
final class HomeView {
    static final int VAULT=148,SETTINGS=149,RETURN=150,LIBRARY=151;
    private static final int CENTER=542;
    private static final Color SHADOW=c(0x091522),LIGHT=c(0xffe39a),FOAM=c(0x95e6ed);
    private static final Shape TITLE=font(BRUSH,152)
            .createGlyphVector(new FontRenderContext(null,true,true),"余烬之境").getOutline();
    private HomeView(){}

    static void draw(Graphics2D g,GamePanel ui){
        SceneCache.draw(g,ui.arena.art.harbor,0,0,1440,810);
        rect(g,grad(495,alpha(SHADOW,0),315,alpha(SHADOW,.44)),0,495,1440,315);
        if(!ui.reduced)Skin.sparks(g,ui.clock,0,1440);
        if(ui.screen==GamePanel.Screen.OPTIONS){
            settings(g,ui);return;
        }
        glow(g,CENTER,520,425,alpha(SHADOW,.48));
        Skin.emblem(g,CENTER,122,1.15);
        Graphics2D title=(Graphics2D)g.create();
        var bounds=TITLE.getBounds2D();
        title.translate(CENTER-bounds.getCenterX(),232-bounds.getCenterY());
        int y=(int)bounds.getY(),h=(int)bounds.getHeight();
        title.translate(0,5);line(title,alpha(SHADOW,.9),10,TITLE);title.translate(0,-5);
        line(title,c(0x432116),5,TITLE);line(title,LIGHT,1.8f,TITLE);
        fill(title,grad(y,c(0xfff9d3),h,c(0xf4a838)),TITLE);
        title.dispose();
        Skin.ornament(g,CENTER,342,255);
        text(g,"秘 藏 寻 踪",CENTER,317,KAI,24,FOAM);
        Tower auto=ui.journal==null||ui.readFailed?null:ui.journal.preview(AUTO);
        boolean resume=auto!=null&&auto.duel.hero.isAlive();
        int row=resume?382:392;
        int gap=resume?44:47;
        if(resume){
            entry(g,ui,59,"继续旅途",row,true);row+=gap;
        }
        entry(g,ui,11,"经典爬塔",row,true);row+=gap;
        entry(g,ui,RaidView.OPEN,"卡牌远征",row,ui.journal!=null);row+=gap;
        entry(g,ui,VAULT,"收藏品",row,ui.journal!=null);row+=gap;
        entry(g,ui,LIBRARY,"牌库",row,ui.journal!=null);row+=gap;
        entry(g,ui,CatalogView.OPEN,"图鉴",row,ui.journal!=null);row+=gap;
        entry(g,ui,68,"旅人战绩",row,ui.journal!=null);row+=gap;
        entry(g,ui,SETTINGS,"设置",row,true);
        entry(g,ui,7,"切换账号",row+gap,true);
        if(ui.journal!=null)save(g,ui,auto);
        if(ui.readFailed&&!ui.busy)
            text(g,"存档读取失败，请点击左上角重试",CENTER,771,UI,18,LIGHT);
        else if(!ui.message.isEmpty())text(g,ui.message,CENTER,771,UI,18,LIGHT);
        text(g,"3.1",1386,774,NUM,18,alpha(BONE,.73));
    }
    private static void entry(Graphics2D g,GamePanel ui,int id,String label,int y,boolean enabled){
        if(enabled&&!ui.busy)ui.buttons.put(id,new Rectangle(CENTER-140,y-21,280,42));
        boolean selected=enabled&&(ui.focus==id||ui.focus<0&&ui.buttons.size()==1);
        int size=selected?34:31;
        if(selected){
            glow(g,CENTER,y,119,alpha(c(0xffb94b),.16));
            for(int s:new int[]{-1,1}){
                int x=CENTER+s*99;
                fill(g,LIGHT,poly(x-s*10,y,x+s*5,y-6,x,y,x+s*5,y+6));
                gem(g,x+s*15,y,4,LIGHT);
                rect(g,new GradientPaint(x+s*21,y,GOLD,x+s*74,y,alpha(GOLD,0)),s>0?x+21:x-74,y,53,1);
            }
        }
        text(g,label,CENTER,y,UI,size,!enabled?alpha(BONE,.4):selected?LIGHT:BONE);
    }
    private static void save(Graphics2D g,GamePanel ui,Tower auto){
        boolean hot=ui.focus==64;
        if(!ui.busy)ui.buttons.put(64,new Rectangle(22,20,282,76));
        Shape binding=cut(33,27,51,61,7);
        line(g,SHADOW,6,binding);
        fill(g,grad(27,c(0xb84233),61,c(0x661c24)),binding);
        line(g,hot?BONE:GOLD,1.5f,binding);
        icon(g,"book",59,57,1.3,LIGHT);
        String player=ui.player;
        int size=23;
        while(size>15&&g.getFontMetrics(font(UI,size)).stringWidth(player)>196)size--;
        if(g.getFontMetrics(font(UI,size)).stringWidth(player)>196)player=player.substring(0,10)+"…";
        text(g,player,98+g.getFontMetrics(font(UI,size)).stringWidth(player)/2,42,UI,size,hot?BONE:LIGHT);
        String status=ui.busy?"读取中":ui.readFailed?"重试":auto!=null&&auto.duel.hero.isAlive()?
                auto.region().title+" "+auto.floor()+" 层":ui.journal.exists(MANUAL)||ui.journal.exists(AUTO)?"查看进度":"暂无记录";
        String info="存档  ·  "+status;
        text(g,info,98+g.getFontMetrics(font(UI,16)).stringWidth(info)/2,74,UI,16,hot?BONE:FOAM);
    }
    private static void settings(Graphics2D g,GamePanel ui){
        rect(g,alpha(SHADOW,.63),0,0,1440,810);
        Skin.panel(g,1);
        Skin.heading(g,"游戏设置",170,1);
        Skin.ornament(g,720,215,167);
        ui.button(g,28,720,274,360,"音效  [M]    "+(ui.sound.effects?"开":"关"),false,!ui.sound.unavailable);
        ui.button(g,29,720,340,360,"战斗音乐    "+(ui.sound.musicOn?"开":"关"),false,!ui.sound.unavailable);
        ui.button(g,6,720,406,360,"减弱动画    "+(ui.reduced?"开":"关"),false,true);
        ui.button(g,90,720,472,360,(ui.fullscreen()?"切换窗口":"切换全屏")+"  [F11]",false,true);
        ui.button(g,91,720,538,360,"战斗速度   ×"+ui.speed,false,true);
        ui.button(g,5,720,632,360,"返回主菜单",true,true);
    }
}
