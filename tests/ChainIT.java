package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

public class ChainIT {
    static Combo chain(int time,int extra){return new Combo(248+time,248,extra);}
    static void verify()throws Exception{
        ui=example();
        var art=ui.arena.art;
        for(int impact:new int[]{248,265})for(int n=1;n<=5;n++){
            int extra=Combo.GAP*(n-1);
            for(int t=-impact;t<=extra+375;t++){
                var c=new Combo(t+impact,impact,extra);
                check(c.hitTime()==(t<0?t:t<extra?t%Combo.GAP:t-extra));
                check((c.flightTime()==0)==(t>=0&&t<=extra&&t%Combo.GAP==0));
                for(var hero:art.attacks){
                    int f=hero.attackFrame(c);
                    if(c.linking())check(f!=0&&f!=1&&f!=7&&f!=8&&f!=9);
                    if(t<0||extra==0)check(f==hero.frame(c.age()));
                    if(t==extra+375)check(f==8);
                    if(t>0&&t<=extra&&t%Combo.GAP==0)
                        check(f==hero.attackFrame(new Combo(t+impact-1,impact,extra)));
                }
                for(int id:new int[]{1,7}){
                    var m=art.monsters[id];
                    int f=m.attackFrame(c,true);
                    if(c.linking())check(f>=2&&f<=5&&m.advance(c)>=65);
                    if(t==extra+375)check(f==0&&m.advance(c)==0);
                    if(t>0&&t<=extra&&t%Combo.GAP==0){
                        var prev=new Combo(t+impact-1,impact,extra);
                        check(m.attackFrame(prev,true)==f&&Math.abs(m.advance(prev)-m.advance(c))<1);
                    }
                }
            }
        }
        int[] times={0,100,170,235,300,360,405,440,540,780};
        var sheet=new BufferedImage(200*times.length,5*160,BufferedImage.TYPE_INT_RGB);
        for(int row=0;row<5;row++)for(int k=0;k<times.length;k++){
            var g=sheet.createGraphics();
            g.translate(200*k,row*160);g.clipRect(0,0,200,160);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(k%2==0?new Color(0x1c2540):new Color(0x232d47));g.fillRect(0,0,200,160);
            var c=chain(times[k],Combo.GAP);
            if(row<3){
                var hero=art.attacks[row];
                int x=row==2?96:row==1?64:42;
                hero.attack(g,x,149,134,c);
                hero.release(g,x,149,134,500,c,Color.CYAN);
            }else art.monsters[row==3?1:7].attack(g,139,150,120,-200,c,true);
            g.dispose();
        }
        ImageIO.write(sheet,"png",new File("evidence/link.png"));
        System.out.println("PASS no idle between strikes, connected poses, contact timing, forward stance and final recovery");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
