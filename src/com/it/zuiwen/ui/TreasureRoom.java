package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 宝库中的容器始终使用原始位置和编号，搜过后不重排。 */
final class TreasureRoom {
    private static final Color NIGHT=c(0x0e0b20),LIGHT=c(0xffe4a7),MINT=c(0x82edd4),
            ALERT=c(0xff9982),SOFT=c(0xd3cfe0);
    private final Graphics2D g;
    private final RaidView v;
    private final Raid r;
    private final RaidRoute m;
    private final Art art;

    TreasureRoom(Graphics2D g,RaidView v,Art art){
        this.g=g;this.v=v;this.art=art;r=v.r;m=r.route;
    }
    void draw(){
        if(m.remaining()==0)choose();
        else{
            rect(g,grad(91,alpha(NIGHT,0),130,alpha(NIGHT,.73)),0,91,1440,130);
            rect(g,alpha(NIGHT,.73),0,221,1440,530);
            v.salvage.drawSearch(g);
        }
        footer();
    }
    private void choose(){
        int n=v.actions.size()-1;
        rect(g,grad(579,alpha(NIGHT,0),168,alpha(NIGHT,.97)),0,579,1440,174);
        glow(g,277,180,215,alpha(NIGHT,.42));
        text(g,"锁门".equals(m.title)?"封印宝库":"物资搜寻",277,149,BRUSH,60,LIGHT);
        rule(g,277,188,163);
        int left=m.freeSearches();
        text(g,"免费搜索",205,218,UI,22,BONE);
        for(int i=0;i<3;i++){
            int x=279+i*29;
            gem(g,x,218,12,GOLD);gem(g,x,218,10,NIGHT);
            if(i<left){
                glow(g,x,218,23,alpha(MINT,.48));
                gem(g,x,218,8,MINT);
            }
        }
        text(g,left+" / 3",387,217,NUM,23,MINT);
        if(m.bonusSearch())text(g,"+1",445,217,NUM,21,GOLD);

        int cols=n==4?2:3;
        for(int i=0;i<n;i++){
            int count=Math.min(cols,n-i/cols*cols);
            int x=989+(2*(i%cols)-count+1)*(cols==2?164:137);
            int y=n==3?265:110+i/cols*309;
            tile(i,x,y);
        }
        leave(n);
    }
    private void leave(int n){
        boolean hot=v.paint.hit(FIRST+n,144,660,266,58);
        Shape rim=cut(144,660,266,58,18);
        fill(g,grad(660,hot?c(0x754d45):c(0x40314c),58,NIGHT),rim);
        line(g,hot?BONE:GOLD,2,rim);
        line(g,alpha(GOLD,.4),1,cut(149,665,256,48,15));
        for(int side:new int[]{-1,1})gem(g,277+side*132,689,6,LIGHT);
        text(g,"离开房间",264,689,KAI,28,hot?LIGHT:BONE);
        line(g,GOLD,2,new Line2D.Double(335,689,359,689));
        fill(g,GOLD,poly(346,681,362,689,346,697,351,689));
    }
    private void footer(){
        rect(g,alpha(NIGHT,.97),0,751,1440,59);
        rect(g,alpha(GOLD,.45),0,751,1440,1);
        var col=m.threat>=20?ALERT:SOFT;
        String warning=m.warning();
        if(r.kit.clock<0&&m.remaining()==0){
            int hover=v.ui.focus-FIRST;
            if(hover==v.actions.size()-1)warning="离开后，未搜索的容器将无法再打开";
            else if(hover>=0&&hover<v.actions.size()-1&&m.searchCost(hover)>0){
                int next=Math.min(100,m.threat+m.searchCost(hover));
                warning="威胁  "+m.threat+" → "+next+"    ·    "+(m.containerName(hover).equals("保险箱")?
                    (m.searchCost(hover)==15?"强开 +15":"额外搜索 +5，强开 +15"):"免费次数已用完");
            }
        }
        int size=19;
        while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(warning)>628)size--;
        text(g,warning,333,780,UI,size,col);
        int x=672;
        String[] labels={"背包 "+r.used(r.bag)+" / "+r.bagSize,"保险箱 "+r.used(r.safe)+" / "+r.safeSize,
                "已保护 "+r.protectedValue()+" 金","阵亡损失 "+r.risk()+" 金"};
        for(int i=0;i<labels.length;i++){
            int w=i<2?164:209;
            gem(g,x,780,4,DULL);
            text(g,labels[i],x+w/2,780,UI,19,i<2?BONE:i==2?MINT:ALERT);
            x+=w;
        }
    }
    static Shape arch(int x,int y,int w,int h){
        var p=new Path2D.Double();
        p.moveTo(x-w,y+34);
        p.quadTo(x-w+17,y+34,x-w+24,y+16);
        p.quadTo(x-w+52,y+16,x,y);
        p.quadTo(x+w-52,y+16,x+w-24,y+16);
        p.quadTo(x+w-17,y+34,x+w,y+34);
        p.lineTo(x+w,y+h-16);p.lineTo(x+w-16,y+h);
        p.lineTo(x-w+16,y+h);p.lineTo(x-w,y+h-16);
        p.closePath();return p;
    }
    private void tile(int i,int x,int y){
        String name=m.containerName(i);
        int prop=switch(name){
            case "书架"->0;
            case "药箱"->1;
            case "保险箱"->3;
            default->i%2==0?2:4;
        };
        boolean safe=prop==3,done=v.actions.get(i).run()==null;
        boolean hot=!done&&v.paint.hit(FIRST+i,x-124,y+11,248,279);
        int cost=m.searchCost(i);
        if(hot)y-=5;
        Color edge=done?c(0x817989):hot?LIGHT:safe?c(0xffb277):c(0xccaa76);
        Shape frame=arch(x,y,124,290);
        line(g,alpha(NIGHT,.75),7,frame);
        fill(g,grad(y,done?c(0x242337):safe?c(0x593040):hot?c(0x51415a):c(0x302947),
                260,alpha(NIGHT,.96)),frame);
        line(g,grad(y,edge,290,alpha(edge,hot?.96:.63)),hot?2.6f:1.6f,frame);
        line(g,alpha(edge,.32),1,arch(x,y+6,118,278));
        gem(g,x,y+2,7,edge);gem(g,x,y+2,4,safe?ALERT:NIGHT);
        if(!done){
            glow(g,x,y+100,102,alpha(safe?ALERT:GOLD,hot?.46:.2));
            fill(g,alpha(NIGHT,.57),new Ellipse2D.Double(x-80,y+147,160,19));
        }
        var composite=g.getComposite();
        if(done)g.setComposite(AlphaComposite.SrcOver.derive(.32f));
        int size=hot?154:142;
        v.paint.sprite(art.searchProps[prop],x,y+163,size,size);
        g.setComposite(composite);
        var badge=poly(x-113,y+52,x-95,y+34,x-77,y+52,x-95,y+70);
        fill(g,NIGHT,badge);line(g,edge,1.5f,badge);
        text(g,""+(i+1),x-95,y+51,NUM,18,edge);
        text(g,name,x,y+186,KAI,30,done?SOFT:safe?LIGHT:BONE);
        String loot=switch(prop){
            case 0->"偏向实体牌";
            case 1->"药品与卷轴";
            case 3->"稀有卡或珍宝";
            default->"偏向珍宝";
        };
        text(g,loot,x,y+218,UI,18,done?alpha(SOFT,.6):SOFT);
        rule(g,x,y+239,103);
        String price=done?"已搜寻":cost==0?"免费搜索":(safe?"强开  ":"")+"威胁 +"+cost;
        text(g,price,done?x+13:x,y+261,UI,20,done?SOFT:cost==0?MINT:ALERT);
        if(done){
            line(g,MINT,3,new Line2D.Double(x-42,y+261,x-36,y+267));
            line(g,MINT,3,new Line2D.Double(x-36,y+267,x-25,y+254));
        }
    }
}

