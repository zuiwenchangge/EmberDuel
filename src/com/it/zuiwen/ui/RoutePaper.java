package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 两种玩法共用纸面、笔迹和首领图章。路线与选项仍由各自的存档决定。 */
final class RoutePaper {
    private RoutePaper(){}
    static final Color PEN=c(0x39291e), PAPER=c(0xf8dfa6), WINE=c(0x933e26);
    static final Shape SHEET=ragged(240,0,942,1910,9);
    static Shape ragged(int x,int y,int w,int h,int size){
        Polygon p=new Polygon();
        var rng=new java.util.Random(837);
        for(int i=0;i<w;i+=9)p.addPoint(x+i,y+rng.nextInt(size));
        for(int j=0;j<h;j+=9)p.addPoint(x+w-rng.nextInt(size)-(j%171==0?size:0),y+j);
        for(int i=w;i>0;i-=9)p.addPoint(x+i,y+h-rng.nextInt(size));
        for(int j=h;j>0;j-=9)p.addPoint(x+rng.nextInt(size)+(j%207==0?size:0),y+j);
        return p;
    }

    // 调用方在绘制节点后恢复剪裁区域。
    static void clip(Graphics2D g,Art art,int map,int top,int bottom){
        g.translate(0,top);
        // 保持破边尺寸，深渊卷轴沿纵向缩短。
        double ratio=(bottom-top)/1910.;
        Shape edge=AffineTransform.getScaleInstance(1,ratio).createTransformedShape(SHEET);
        line(g,alpha(Color.BLACK,.56),13,edge);
        fill(g,PAPER,edge);g.clip(edge);
        SceneCache.draw(g,art.vellum,240,0,942,bottom-top);
        rect(g,alpha(map==1?c(0x9ccad6):map==2?c(0xb195c1):PAPER,map==0?.10:.32),240,0,942,bottom-top);
        g.translate(0,-top);
    }
    // 两道不重合的笔锋，保留纸面上的手绘圈痕。
    static void ring(Graphics2D g,int x,int y,int r,Color ink){
        line(g,ink,5,new Arc2D.Double(x-r,y-r,r*2,r*2,127,343,Arc2D.OPEN));
        line(g,ink,1.6f,new Arc2D.Double(x-r-4,y-r-2,2*r+6,2*r+5,136,110,Arc2D.OPEN));
        line(g,ink,2,new Arc2D.Double(x-r+2,y-r+2,2*r-6,2*r-5,32,108,Arc2D.OPEN));
    }

    static void boss(Graphics2D g,Art art,Chapter ch,int x,int y,String title,boolean hot){
        var image=art.mapBosses[ch.ordinal()];
        glow(g,x,y,149,hot?BONE:GOLD);
        for(int i=0;i<24;i++){
            double a=i*Math.PI/12;
            gem(g,x+(int)(93*Math.cos(a)),y+(int)(77*Math.sin(a)),i%3==0?6:3,WINE);
        }
        line(g,alpha(WINE,.67),2,new Ellipse2D.Double(x-86,y-70,172,140));
        int w=image.getWidth()*144/image.getHeight();
        g.drawImage(image,x-w/2,y-80,w,144,null);
        fill(g,hot?WINE:PEN,cut(x-99,y+52,198,38,13));
        text(g,title,x,y+71,KAI,24,BONE);
    }
}
