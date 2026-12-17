package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.event.KeyEvent;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;

/** 只读演出层。剧情回看不创建战斗，也不触碰游戏随机序列。 */
final class Chronicle {
    private static final int OPENING=3700, BOSS=4300;
    private final GamePanel ui;
    private final Art art;
    private Chapter film;
    private boolean gallery,boss;
    private long ms;
    Chronicle(GamePanel ui){this.ui=ui;art=ui.arena.art;}
    boolean active(){return gallery||film!=null;}
    boolean playing(){return film!=null;}
    static Color tint(Chapter c){
        return switch(c){case BELL->c(0xffbc70);case FROST->c(0x94f1ff);case NIGHT->c(0xf3adff);};
    }
    private void reset(){
        ui.buttons.clear();ui.focus=-1;ui.sound.stopScene();ui.repaint();
    }
    void open(){
        if(ui.screen!=GamePanel.Screen.ROUTE||ui.tower.phase()!=Tower.Phase.MAP)return;
        gallery=true;reset();
    }
    void start(Chapter chapter,boolean arrival){
        if(ui.reduced&&!gallery)return;
        reset();film=chapter;boss=arrival;ms=0;
        if(!ui.reduced)ui.sound.play(switch(chapter){
            case BELL->Sound.Cue.TOLL;case FROST->Sound.Cue.CHIMES;case NIGHT->Sound.Cue.ECLIPSE;
        });
    }
    void leave(){
        if(playing())film=null;
        else gallery=false;
        reset();
    }
    void tick(long dt){
        if(!playing()||ui.reduced)return;
        ms+=dt*(gallery?1:ui.speed);
        if(ms>=(boss?BOSS:OPENING)){
            if(gallery&&!boss)start(film,true);
            else leave();
        }
    }
    void key(int k){
        if(k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_J){leave();return;}
        if(playing()){
            if(k==KeyEvent.VK_SPACE||k==KeyEvent.VK_ENTER)skip();
            return;
        }
        if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3)choose(97+k-KeyEvent.VK_1);
        else if(k==KeyEvent.VK_ENTER||k==KeyEvent.VK_SPACE)choose(ui.focus<97?97:ui.focus);
        else if(k==KeyEvent.VK_UP||k==KeyEvent.VK_LEFT||k==KeyEvent.VK_DOWN||k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_TAB){
            int delta=k==KeyEvent.VK_UP||k==KeyEvent.VK_LEFT?-1:1;
            ui.focus=ui.focus<97?97:97+Math.floorMod(ui.focus-97+delta,4);
            ui.repaint();
        }
    }
    void skip(){
        if(gallery&&!boss)start(film,true);
        else leave();
    }
    void choose(int id){
        if(playing()){skip();return;}
        if(id==100)leave();
        else if(id>=97&&id<=99)start(Chapter.values()[id-97],false);
    }
    void draw(Graphics2D g){
        if(!playing()){list(g);return;}
        int length=boss?BOSS:OPENING;
        double u=ui.reduced?.58:clamp(ms/(double)length);
        double reveal=ui.reduced?1:clamp(ms/440.);
        int time=ui.reduced?0:(int)ms;
        Color accent=tint(film);
        rect(g,c(0x05070d),0,0,1440,810);
        Graphics2D scene=(Graphics2D)g.create();
        int bars=(int)(126+20*cos(u*PI));
        scene.clipRect(0,bars,1440,810-bars*2);
        if(boss){
            scene.drawImage(art.omens[film.ordinal()],-230+(int)(u*146),90,1850,630,null);
            if(film==Chapter.BELL){
                for(int i=0;i<3;i++){
                    double p=(u*2+i/3.)%1;
                    int r=(int)(64+p*672);
                    line(scene,alpha(accent,.42*(1-p)),3,new Ellipse2D.Double(1045-r,368-r*.54,2*r,1.08*r));
                }
            }else if(film==Chapter.FROST){
                for(int i=0;i<19;i++){
                    int x=(i*179+47)%1450,h=(int)((60+(i*41)%203)*reveal);
                    fill(scene,grad(707-h,alpha(accent,.54),max(1,h),alpha(c(0x185fb2),.17)),
                            poly(x-42,710,x+77,710-h,x+47,701));
                }
            }else{
                int eye=1052+(int)(146*u);
                glow(scene,eye,289,152,alpha(c(0xd536ff),.52+.19*sin(14*u)));
                for(int i=0;i<5;i++){
                    int x=(int)(1440-((u*1942+304*i)%1942));
                    fill(scene,alpha(NIGHT,.52),poly(x,180,x+23,178,x+6,204,x-11,222));
                }
            }
        }else{
            scene.drawImage(art.maps[film.ordinal()],-60-(int)(95*u),-20,1600,850,null);
            rect(scene,grad(325,alpha(NIGHT,0),395,alpha(NIGHT,.82)),0,320,1440,450);
            // 近景废墟与远景反向移动，给出纵深。
            for(int i=0;i<14;i++){
                int x=(int)((i*293+time*.054)%1630)-90;
                int y=626+(i*27)%91;
                fill(scene,alpha(c(0x090b14),.83),poly(x-154,745,x-77,y+16,x,y,x+33,y-20,x+98,y+17,x+163,745));
            }
        }
        if(film==Chapter.BELL)Skin.sparks(scene,time,0,1440);
        else Stage.weather(scene,film,time,795);
        rect(scene,new GradientPaint(0,0,alpha(c(0x050811),.97),980,0,alpha(NIGHT,0)),0,0,1100,810);
        rect(scene,grad(bars,alpha(NIGHT,.6),87,alpha(NIGHT,0)),0,bars,1440,87);
        scene.dispose();
        Graphics2D caption=(Graphics2D)g.create();
        double opacity=ui.reduced?1:clamp((ms-210)/490.);
        caption.setComposite(AlphaComposite.SrcOver.derive((float)opacity));
        int x=353-(int)(48*pow(1-opacity,2));
        text(caption,boss?film.title+"     /     章节首领":"远 征     ·     "+new String[]{"壹","贰","叁"}[film.ordinal()],x,284,KAI,30,accent);
        text(caption,boss?film.nameOfBoss():film.title,x,381,BRUSH,94,BONE);
        Skin.ornament(caption,x,451,212);
        text(caption,boss?"「"+film.quote+"」":film.opening,x,514,KAI,24,BONE);
        caption.dispose();
        text(g,boss?film.rule:film.route,720,752,UI,20,BONE);
        text(g,ui.reduced?(boss?"返回  [Esc]":"下一幕  [空格]"):"跳过  [空格 / Esc]",1275,64,UI,18,Skin.SAND);
        rect(g,alpha(DULL,.4),65,792,1310,2);
        rect(g,accent,65,792,(int)(1310*u),2);
        if(!ui.reduced){
            double fade=max(1-reveal,clamp((ms-length+320.)/320.));
            rect(g,alpha(Color.BLACK,fade),0,0,1440,810);
        }
    }
    private void list(Graphics2D g){
        rect(g,c(0x0b101c),0,0,1440,810);
        text(g,"章 回 录",720,67,BRUSH,60,BONE);
        text(g,"选择章节回看序幕和首领登场，当前进度保持不变",720,127,UI,19,Skin.SAND);
        for(Chapter c:Chapter.values()){
            int i=c.ordinal(),id=97+i,y=173+191*i;
            Color ink=tint(c);
            boolean active=c==ui.tower.region();
            Shape box=cut(142,y,1156,171,18),old=g.getClip();
            g.clip(box);
            g.drawImage(art.omens[i],418,y-(i==1?28:50),880,289,null);
            rect(g,new GradientPaint(510,0,c(0x101520),825,0,alpha(NIGHT,0)),142,y,1156,171);
            fill(g,alpha(ink,ui.hot(id)*.16),box);
            g.setClip(old);line(g,ui.focus==id?BONE:alpha(ink,active?1:.59),ui.focus==id?3:1.5f,box);
            text(g,"0"+(i+1),221,y+84,NUM,45,ink);
            text(g,c.title,413,y+61,BRUSH,49,BONE);
            text(g,"首领  ·  "+c.nameOfBoss(),413,y+119,UI,20,ink);
            if(active)text(g,"当前章节",621,y+64,UI,18,ink);
            fill(g,alpha(NIGHT,.85),cut(1100,y+61,161,51,12));
            text(g,(i+1)+"   播放",1180,y+86,KAI,25,BONE);
            ui.buttons.put(id,new Rectangle(142,y,1156,171));
        }
        ui.button(g,100,1220,68,245,"返回地图  [Esc]",false,true);
        text(g,"1 / 2 / 3  播放      ·      空格  下一幕      ·      Esc  返回",720,763,UI,18,Skin.SAND);
    }
}
