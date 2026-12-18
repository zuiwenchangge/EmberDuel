package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.font.FontRenderContext;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;

/** 登录后的港口。存档只读预览，点击继续时才恢复旅途。 */
final class HomeView {
    static final int VAULT=148,SETTINGS=149,RETURN=150,LIBRARY=151,CITY=152;
    static final int TRAINING=156,ABANDON=153,CANCEL=154,CONFIRM=155;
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
        text(g,"百 变 构 筑",CENTER,317,KAI,24,FOAM);
        boolean ready=ui.journal!=null&&!ui.readFailed;
        Tower auto=ready?ui.journal.preview(AUTO):null;
        boolean raid=ready&&ui.journal.raiding();
        boolean resume=raid||ready&&ui.journal.climbing();
        int row=resume?364:374;
        int gap=resume?38:41;
        if(resume){
            entry(g,ui,59,"继续旅途",row,true);row+=gap;
        }
        entry(g,ui,11,"经典爬塔",row,true);row+=gap;
        entry(g,ui,RaidView.OPEN,"卡牌远征",row,ready);row+=gap;
        entry(g,ui,TRAINING,"训练场",row,true);row+=gap;
        entry(g,ui,CITY,"主城",row,ui.journal!=null);row+=gap;
        entry(g,ui,VAULT,"收藏品",row,ui.journal!=null);row+=gap;
        entry(g,ui,LIBRARY,"牌库",row,ui.journal!=null);row+=gap;
        entry(g,ui,CatalogView.OPEN,"图鉴",row,ui.journal!=null);row+=gap;
        entry(g,ui,68,"旅人战绩",row,ui.journal!=null);row+=gap;
        entry(g,ui,SETTINGS,"设置",row,true);
        entry(g,ui,7,"切换账号",row+gap,true);
        if(ui.journal!=null)save(g,ui,auto);
        if(resume){
            boolean hot=ui.focus==ABANDON;
            if(!ui.busy)ui.buttons.put(ABANDON,new Rectangle(31,106,154,44));
            var box=cut(31,106,154,44,9);
            fill(g,hot?c(0x682f31):alpha(SHADOW,.72),box);
            line(g,alpha(hot?LIGHT:c(0xe8a089),.82),1.4f,box);
            text(g,raid?"放弃远征":"放弃旅途",108,128,UI,20,hot?LIGHT:c(0xffc6aa));
        }
        if(ui.readFailed&&!ui.busy)
            text(g,"存档读取失败，请点击左上角重试",CENTER,771,UI,18,LIGHT);
        else if(raid&&ui.journal.climbing())text(g,"旧档有两段旅途，请选择要保留的模式",CENTER,777,UI,18,LIGHT);
        else if(!ui.message.isEmpty())text(g,ui.message,CENTER,777,UI,18,LIGHT);
        text(g,"3.3.2",1386,774,NUM,18,alpha(BONE,.73));
    }
    private static void entry(Graphics2D g,GamePanel ui,int id,String label,int y,boolean enabled){
        if(enabled&&!ui.busy)ui.buttons.put(id,new Rectangle(CENTER-140,y-19,280,38));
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
        String status=ui.busy?"读取中":ui.readFailed?"重试":ui.journal.raiding()?
                "卡牌远征 "+(ui.journal.raidFloor()==0?"入口":ui.journal.raidFloor()+" 层"):
                auto!=null&&auto.duel.hero.isAlive()?"经典爬塔 "+auto.floor()+" 层":
                ui.journal.exists(MANUAL)||ui.journal.exists(AUTO)?"查看进度":"暂无记录";
        String info="存档  ·  "+status;
        text(g,info,98+g.getFontMetrics(font(UI,16)).stringWidth(info)/2,74,UI,16,hot?BONE:FOAM);
    }
    static void confirmJourney(Graphics2D g,GamePanel ui,boolean raid,int target){
        SceneCache.draw(g,ui.arena.art.harbor,0,0,1440,810);
        rect(g,alpha(SHADOW,.68),0,0,1440,810);
        var panel=cut(343,200,754,410,25);
        fill(g,grad(200,c(0x203744),410,SHADOW),panel);
        line(g,alpha(GOLD,.83),2,panel);
        String mode=raid?"卡牌远征":"经典爬塔";
        text(g,"放弃当前的"+mode+"？",720,270,KAI,40,LIGHT);
        Skin.ornament(g,720,314,208);
        String next=switch(target){
            case RaidView.OPEN -> "进入卡牌远征";
            case 60 -> "读取经典爬塔手动档";
            case 59 -> "继续经典爬塔";
            case 11 -> "开始经典爬塔";
            default -> "返回主菜单";
        };
        text(g,"确认后将"+next+"。",720,357,UI,23,FOAM);
        text(g,raid?"按阵亡结算，本局金币和未保护的物品会丢失。":"本次爬塔的自动进度将被清除。",720,409,UI,22,BONE);
        text(g,raid?"保险箱内的物品和已投保装备会保留。":"独立手动存档、战绩和图鉴会保留。",720,445,UI,21,BONE);
        ui.button(g,CANCEL,570,531,245,"取消  [Esc]",true,!ui.busy);
        ui.button(g,CONFIRM,870,531,245,"确认放弃",false,!ui.busy);
        if(ui.busy)text(g,"正在保存…",720,579,UI,18,FOAM);
        else if(!ui.message.isEmpty())text(g,"操作未完成，请取消并刷新存档后重试",720,579,UI,18,LIGHT);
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
