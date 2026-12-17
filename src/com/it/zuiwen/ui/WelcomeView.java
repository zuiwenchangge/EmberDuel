package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;

/** 载入与账号页共用同一张封面，画框外为选角页的暮色背景。 */
public final class WelcomeView {
    public static final String COVER="portrait-welcome";
    private static final Color INK=c(0x101222);
    private static final Shape TITLE=font(BRUSH,128)
            .createGlyphVector(new FontRenderContext(null,true,true),"余烬之境").getOutline();
    private WelcomeView(){}

    public static void draw(Graphics2D g,BufferedImage cover,double time){
        Shape clip=g.getClip();
        Shape artwork=cut(84,65,686,684,15);
        fill(g,INK,cut(77,58,700,698,21));
        g.clip(artwork);
        // 三人都在主图左侧，留出掌心星光与右边框之间的空隙。
        SceneCache.draw(g,cover,84,65,1012,1012*cover.getHeight()/cover.getWidth());
        rect(g,grad(404,alpha(INK,0),219,INK),84,404,686,345);
        Skin.sparks(g,time,84,686);
        g.setClip(clip);
        frame(g,77,700,c(0xe4baf8));
        Graphics2D title=(Graphics2D)g.create();
        var bounds=TITLE.getBounds2D();
        title.translate(427-bounds.getCenterX(),589-bounds.getCenterY());
        line(title,alpha(c(0x120a1e),.82),8,TITLE);
        fill(title,grad(-55,c(0xfff9df),114,c(0xeeb464)),TITLE);
        title.dispose();
        Skin.ornament(g,427,670,269);
        text(g,"3.3.1    ·    贪婪与代价",427,707,UI,18,Skin.SAND);

        Shape panel=cut(809,58,554,698,21);
        fill(g,grad(58,c(0x1e2037),698,c(0x090e19)),panel);
        g.clip(panel);
        glow(g,1086,96,224,alpha(c(0x8c65d6),.22));
        g.setClip(clip);
        frame(g,809,554,GOLD);
        glow(g,1086,108,84,alpha(GOLD,.12+.05*Math.sin(time/850)));
        Skin.emblem(g,1086,106,.93);
    }

    private static void frame(Graphics2D g,int x,int width,Color accent){
        Shape border=cut(x,58,width,698,21);
        line(g,alpha(Color.BLACK,.8),7,border);
        line(g,grad(58,accent,698,DULL),1.7f,border);
        line(g,alpha(GOLD,.52),1,cut(x+7,65,width-14,684,15));
        for(int side:new int[]{-1,1})for(int end:new int[]{-1,1}){
            Graphics2D a=(Graphics2D)g.create();
            a.translate(x+width/2+side*width/2,407+end*349);
            a.scale(-side,-end);
            fill(a,GOLD,poly(9,66,9,23,23,9,66,9,26,13,13,26));
            gem(a,21,21,4,GOLD);
            a.dispose();
        }
        gem(g,x+width/2,748,6,GOLD);
    }

    static void captcha(Graphics2D g,String code,int y,double hot,boolean enabled){
        Shape box=cut(787,y-24,158,48,9);
        fill(g,grad(y-24,c(0x3d3453),48,c(0x201e32)),box);
        line(g,alpha(GOLD,.65+.35*hot),1.4f,box);
        text(g,code,846,y-1,"Consolas",27,enabled?BONE:DULL);
        Color tint=hot>0?BONE:GOLD;
        line(g,tint,2,new Arc2D.Double(903,y-9,18,18,43,278,Arc2D.OPEN));
        fill(g,tint,poly(919,y-12,920,y-3,911,y-4));
    }
}
