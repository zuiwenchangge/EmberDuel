package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.util.HashMap;

final class Ink {
    static final Color GOLD=c(0xf3cb88), BONE=c(0xfff2d6), DULL=c(0xb49464), NIGHT=c(0x0b171c);
    static final String KAI="KaiTi", BRUSH="STXingkai", UI="Microsoft YaHei", NUM="Georgia";
    private static final HashMap<String,Font> fonts=new HashMap<>();
    static Font font(String name,int size) {
        return fonts.computeIfAbsent(name+size,k->new Font(name,name.equals(BRUSH)?Font.PLAIN:Font.BOLD,size));
    }
    static Color c(int rgb) {return new Color(rgb);}
    static Color alpha(Color col,double fraction) {
        return new Color(col.getRed(),col.getGreen(),col.getBlue(),(int)(255*clamp(fraction)));
    }
    static double clamp(double x) {return Math.min(1,Math.max(0,x));}
    static Polygon poly(int... xy) {
        Polygon p=new Polygon();
        for(int i=0;i<xy.length;i+=2)p.addPoint(xy[i],xy[i+1]);
        return p;
    }
    static Polygon cut(int x,int y,int w,int h,int r) {
        return poly(x+r,y,x+w-r,y,x+w,y+r,x+w,y+h-r,x+w-r,y+h,x+r,y+h,x,y+h-r,x,y+r);
    }
    static void fill(Graphics2D g,Paint color,Shape s) {g.setPaint(color);g.fill(s);}
    static void line(Graphics2D g,Paint color,float width,Shape s) {
        g.setPaint(color);g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(s);
    }
    static GradientPaint grad(int y,Color a,int h,Color b) {return new GradientPaint(0,y,a,0,y+h,b);}
    static void rect(Graphics2D g,Paint p,int x,int y,int w,int h) {
        g.setPaint(p);g.fillRect(x,y,w,h);
    }
    static void glow(Graphics2D g,int x,int y,int r,Color col) {
        g.setPaint(new RadialGradientPaint(x,y,r,new float[]{0,1},new Color[]{col,alpha(col,0)}));
        g.fillOval(x-r,y-r,r*2,r*2);
    }
    static void text(Graphics2D g,String s,int x,int y,String face,int size,Color color) {
        g.setFont(font(face,size));
        FontMetrics fm=g.getFontMetrics();
        int left=x-fm.stringWidth(s)/2,base=y+(fm.getAscent()-fm.getDescent())/2;
        g.setColor(new Color(0,0,0,color.getAlpha()*185/255));g.drawString(s,left+1,base+2);
        g.setColor(color);g.drawString(s,left,base);
    }
    static void gem(Graphics2D g,int x,int y,int r,Color color) {
        fill(g,color,poly(x-r,y,x,y-r,x+r,y,x,y+r));
        fill(g,alpha(BONE,.47*color.getAlpha()/255.),poly(x-r,y,x,y-r,x,y));
    }
    static void rule(Graphics2D g,int x,int y,int w) {
        for(int i:new int[]{-1,1}) {
            rect(g,new GradientPaint(x,y,DULL,x+i*w,y,alpha(GOLD,0)),i<0?x-w:x,y,w,1);
            gem(g,x+i*11,y,2,GOLD);
        }
        gem(g,x,y,5,GOLD);
    }
    static void icon(Graphics2D base,String id,int x,int y,double scale,Color col) {
        Graphics2D g=(Graphics2D)base.create();
        g.translate(x,y);g.scale(scale,scale);
        switch(id) {
            case "sword" -> {
                fill(g,col,poly(-6,2,7,-11,13,-13,11,-7,-2,6));
                fill(g,col,poly(-11,0,-8,-1,1,8,0,11,-5,7,-10,12,-13,9,-8,4));
                fill(g,alpha(NIGHT,.38),poly(-4,4,13,-13,11,-7,-2,6));
            }
            case "shield" -> {
                Shape p=poly(0,-12,11,-8,9,4,6,9,0,13,-6,9,-9,4,-11,-8);
                fill(g,col,p);
                fill(g,alpha(NIGHT,.55),poly(0,-9,8,-6,6,4,0,10));
            }
            case "heart" -> {
                Shape p=poly(-13,-3,-12,-8,-7,-11,-3,-10,0,-7,4,-11,9,-10,13,-6,12,0,0,12);
                line(g,c(0x230f14),5,p);fill(g,grad(-10,c(0xff7658),20,c(0xb51e27)),p);
                line(g,GOLD,1.2f,p);fill(g,BONE,poly(-10,-5,-7,-9,-4,-8));
            }
            case "crown" -> {
                fill(g,col,poly(-13,-8,-6,-2,0,-12,6,-2,13,-8,9,6,-9,6));
                rect(g,col,-9,8,18,2);gem(g,0,0,3,NIGHT);
            }
            case "book" -> {
                for(int i=0;i<2;i++){
                    line(g,col,2,poly(0,-7,5,-10,13,-10,13,8,6,8,0,11));
                    rect(g,col,4,-4,6,1);rect(g,col,4,0,6,1);g.scale(-1,1);
                }
            }
            case "gear" -> {
                for(int i=0;i<8;i++){rect(g,col,-2,-14,5,5);g.rotate(Math.PI/4);}
                line(g,col,5,new Ellipse2D.Double(-8,-8,16,16));
            }
            case "crest" -> {
                for(int i=0;i<8;i++){
                    fill(g,col,poly(0,-21,3,-12,0,-8,-3,-12));
                    g.rotate(Math.PI/4);
                }
                line(g,col,1.3f,new Ellipse2D.Double(-12,-12,24,24));
                fill(g,NIGHT,poly(0,-24,5,-5,4,16,-4,16,-5,-5));
                fill(g,BONE,poly(0,-24,3,-4,2,7,-2,7,-3,-4));
                fill(g,col,poly(-9,5,0,8,9,5,5,10,1,11,1,19,-1,19,-1,11,-5,10));
            }
        }
        g.dispose();
    }
}
