package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.RoutePaper.*;

/** 只读的远征地图。世界坐标自底向上，卷轴位置只在界面里保留。 */
final class RaidScroll {
    static final int STEP=110;
    private static final int CENTER=711,BASE=709,EXTRA=73;
    private static final Color DARK=c(0x101722),
        JADE=c(0x85d9c5), TEAL=c(0x174949), MIST=c(0xbfd4ce);
    private static final String[] NAMES={"GPT","Claude","Gemini"};
    private final RaidView v;
    private final Art art;
    private final GamePanel ui;
    private final Shape key=ragged(1192,111,222,545,6);
    private Graphics2D g;

    RaidScroll(RaidView v,Art art){this.v=v;this.art=art;ui=v.ui;}
    private static int start(RaidRoute m){return m.abyss()?15:0;}
    private static int step(int last){return last==20?86:STEP;}
    private static int clampY(RaidRoute m,int y){
        if(m.abyss())return 0;
        return Math.max(0,Math.min(y,m.lastFloor()*STEP+EXTRA-BASE+205));
    }
    private static int anchor(RaidRoute m){
        return clampY(m,m.floor>=m.lastFloor()-4?m.lastFloor()*STEP:(m.floor-1)*STEP);
    }
    static int offset(RaidRoute m,int desired){return clampY(m,anchor(m)+desired)-anchor(m);}

    private static int x(int row,int count,int lane){
        if(count==1)return CENTER;
        int gap=count==4?186:count==3?251:335;
        return CENTER+(2*lane-count+1)*gap/2+(int)(Math.sin(row*2.1+lane*7.4)*28);
    }
    private static int y(int base,int row,int last,int lane){
        return base-row*step(last)-(row==last?EXTRA:0)+(row%5==0?0:(int)(Math.cos(row*4.4+lane*5)*(last==20?4:9)));
    }
    private void print(String s,int x,int y,String face,int size,Color color){
        g.setFont(font(face,size));var fm=g.getFontMetrics();g.setColor(color);
        g.drawString(s,x-fm.stringWidth(s)/2,y+(fm.getAscent()-fm.getDescent())/2);
    }
    private boolean hit(int id,int x,int y,int w,int h){
        if(id<0)return false;
        ui.buttons.put(id,new Rectangle(x-w/2,y-h/2,w,h));
        return ui.focus==id;
    }
    private void button(int id,String label,int x,int y,int w){
        boolean hot=hit(id,x,y,w,43);
        var b=cut(x-w/2,y-21,w,43,9);
        fill(g,hot?c(0x364749):alpha(DARK,.89),b);
        line(g,alpha(GOLD,hot?1:.5),1.2f,b);
        text(g,label,x,y,UI,18,id<0?c(0x848780):hot?GOLD:BONE);
    }
    void draw(Graphics2D canvas){
        g=(Graphics2D)canvas.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        var m=v.r.route;
        int stride=step(m.lastFloor());
        int base=BASE+anchor(m)+v.mapOffset+start(m)*stride;
        int top=base-m.lastFloor()*stride-EXTRA-120;
        int bottom=base-start(m)*stride+85;
        var old=g.getClip();g.clipRect(0,77,1440,733);
        RoutePaper.clip(g,art,v.r.map,top,bottom);
        graph(m,base);
        g.setClip(old);
        rect(g,grad(77,alpha(DARK,.45),38,alpha(DARK,0)),0,77,1440,38);
        legend(m);
        options(m);
        header(v.r);
        RelicIcon.raid(g,v,art,97,32);
        g.dispose();g=null;
    }

    private void graph(RaidRoute m,int base){
        int first=start(m),last=m.lastFloor();
        String[][] rows=new String[last+1][];
        for(int l=first;l<=last;l++){
            rows[l]=m.nodes(l);
            if(l==first)continue;
            for(int a=0;a<rows[l-1].length;a++)for(int b=0;b<rows[l].length;b++){
                if(!m.linked(l,a,b))continue;
                boolean walked=l<=m.floor&&a==m.path[l-1]&&b==m.path[l];
                boolean next=l==m.floor+1&&a==m.path[m.floor]
                        &&(!"锁门".equals(rows[l][b])||m.guided(l)==b);
                int ax=x(l-1,rows[l-1].length,a),ay=y(base,l-1,last,a);
                int bx=x(l,rows[l].length,b),by=y(base,l,last,b);
                if(by>820||ay<70)continue;
                var curve=new CubicCurve2D.Double(ax,ay,ax,ay-45,bx,by+45,bx,by);
                if(next||walked)line(g,alpha(PAPER,.93),8,curve);
                g.setColor(walked?PEN:next?WINE:alpha(PEN,l<=m.floor+1?.24:.54));
                g.setStroke(new BasicStroke(walked||next?4.2f:2.8f,BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND,10,new float[]{5,9},0));
                g.draw(curve);
            }
        }
        int option=0;
        for(int l=first;l<=last;l++){
            int cy=y(base,l,last,0);
            if(cy< -40||cy>920)continue;
            String floor=l==0?"始":String.valueOf(l);
            boolean active=l==m.floor+1;
            fill(g,active?WINE:alpha(PAPER,.84),cut(286,cy-14,42,28,9));
            print(floor,307,cy,l==0?UI:NUM,17,active?BONE:PEN);
            for(int i=0;i<rows[l].length;i++){
                boolean next=l==m.floor+1&&m.linked(l,m.path[m.floor],i);
                int n=next?option++:-1;
                int px=x(l,rows[l].length,i),py=y(base,l,last,i);
                boolean visited=l<=m.floor&&m.path[l]==i;
                boolean guided=l>m.floor&&i==m.guided(l);
                var mark=m.visible(l)?RaidStamp.of(rows[l][i]):RaidStamp.MIST;
                if(l==last)boss(px,py,n);
                else stamp(mark,px,py,n,visited,visited&&l==m.floor,guided);
            }
        }
    }

    private boolean hot(int i){return i>=0&&(ui.focus==NODE+i||ui.focus==FIRST+i);}
    private void stamp(RaidStamp mark,int x,int y,int n,boolean visited,boolean current,boolean guided){
        boolean next=n>=0,enabled=next&&v.actions.get(n).run()!=null;
        if(enabled&&y>=109&&y<=778)hit(NODE+n,x,y,76,72);
        if(next||current)glow(g,x,y,58,hot(n)?Color.WHITE:current?JADE:GOLD);
        var paper=hot(n)?BONE:enabled?c(0xffdf89):PAPER;
        int r=visited||next?31:22;
        fill(g,paper,new Ellipse2D.Double(x-r,y-r,r*2,r*2));
        if(visited)ring(g,x,y,r,PEN);
        if(next){
            ring(g,x,y,r,enabled?WINE:alpha(PEN,.52));
            if(enabled)line(g,GOLD,3,new Ellipse2D.Double(x-r-5,y-r-5,2*r+10,2*r+10));
            fill(g,enabled?WINE:PEN,new Ellipse2D.Double(x-41,y-36,24,24));
            print(""+(n+1),x-29,y-24,UI,16,BONE);
        }
        mark.draw(g,x,y,next||visited?1.25:1.04,paper);
        if(current){
            var arrow=poly(x-10,y-58,x+10,y-58,x+10,y-51,x+16,y-51,x,y-35,x-16,y-51,x-10,y-51);
            line(g,PEN,4,arrow);fill(g,c(0xff962c),arrow);
        }
        if(guided){gem(g,x+28,y-27,11,TEAL);gem(g,x+28,y-27,6,JADE);}
    }
    private void boss(int x,int y,int n){
        var m=v.r.route;
        var ch=Chapter.at(v.r.map+(m.abyss()?2:1));
        if(n>=0&&y>138&&y<743)hit(NODE+n,x,y,215,172);
        RoutePaper.boss(g,art,ch,x,y,m.abyss()?"深渊化身":ch.nameOfBoss(),hot(n));
    }

    private void legend(RaidRoute m){
        line(g,alpha(Color.BLACK,.42),10,key);
        fill(g,grad(111,c(0xd6e3d8),544,c(0x91b8b9)),key);
        line(g,alpha(TEAL,.72),1.6f,key);
        print("图例",1303,150,BRUSH,35,DARK);
        for(int x:new int[]{1240,1366})gem(g,x,150,5,TEAL);
        int y=194;
        for(var mark:RaidStamp.values()){
            if(mark==RaidStamp.START)continue;
            mark.draw(g,1248,y,.77,MIST);
            print(mark.name,1330,y,UI,19,DARK);
            y+=35;
        }
        if(m.abyss()){
            text(g,"深渊契约",1303,700,KAI,27,GOLD);
            text(g,"撤离卷轴已禁用",1303,743,UI,17,BONE);
            return;
        }
        button(offset(v.r.route,v.mapOffset+STEP)==v.mapOffset?-1:PREV,"上",1223,696,55);
        button(LOCATE,"定位",1303,696,88);
        button(offset(v.r.route,v.mapOffset-STEP)==v.mapOffset?-1:NEXT,"下",1383,696,55);
        text(g,"滚轮翻图  ·  空格定位",1303,754,UI,17,BONE);
    }
    private void wrap(String s,int x,int y,int width,int size,int max,Color ink){
        var fm=g.getFontMetrics(font(UI,size));
        for(int i=0;i<max&&!s.isEmpty();i++){
            int n=1;
            while(n<s.length()&&fm.stringWidth(s.substring(0,n+1))<=width)n++;
            String row=s.substring(0,n);
            if(i==max-1&&n<s.length())row=row.substring(0,n-1)+"…";
            text(g,row,x,y+i*(size+4),UI,size,ink);
            s=s.substring(n);
        }
    }
    private void options(RaidRoute m){
        int f=m.floor+1;
        String area=m.abyss()?"深渊":f<=5?"外围":f<=10?"核心":"禁区";
        text(g,Raid.MAPS[v.r.map],121,144,BRUSH,38,BONE);
        text(g,area+"  ·  第 "+f+" 层",121,184,UI,21,GOLD);
        String exit=f<=5?"5 层免费撤离":f<=10?"10 层免费撤离":f<=15?"击败 15 层首领可撤离":"击败 20 层首领可撤离";
        text(g,exit,121,216,UI,17,JADE);
        rect(g,alpha(GOLD,.5),29,244,184,1);gem(g,121,244,5,GOLD);
        int count=v.actions.size(),gap=count==4?101:count==3?122:133;
        for(int i=0;i<count;i++){
            RaidAction a=v.actions.get(i);
            int y=261+gap*i+(count<3?20:0),h=gap-10;
            boolean enabled=a.run()!=null;
            if(enabled)hit(FIRST+i,121,y+h/2,208,h);
            var b=cut(17,y,208,h,12);
            fill(g,grad(y,hot(i)?c(0x5a442c):c(0x233440),h,DARK),b);
            line(g,enabled?(hot(i)?BONE:GOLD):MIST,hot(i)?2.5f:1.3f,b);
            Color accent=enabled?GOLD:MIST;
            int center=y+(count<3?29:23);
            fill(g,accent,cut(29,center-13,27,27,6));print(""+(i+1),42,center,UI,17,DARK);
            text(g,a.label(),121,center,KAI,26,accent);
            if(a.detail().startsWith("钥匙路线"))gem(g,200,y+22,7,JADE);
            String detail=a.detail();
            int comma=detail.indexOf('，');
            if(count<4&&comma>0&&comma<=10&&detail.length()-comma<=11){
                text(g,detail.substring(0,comma),121,center+36,UI,17,enabled?BONE:MIST);
                text(g,detail.substring(comma+1),121,center+61,UI,17,enabled?BONE:MIST);
            }else wrap(detail,121,center+(count<3?34:28),188,count==4?15:17,count==4?2:3,enabled?BONE:MIST);
        }
        if(m.canExplore())button(REGION,"区域探索 [X]",121,676,200);
        else text(g,m.abyss()?"深渊敌人生命 +25%":"点选路标或按数字键",121,683,UI,17,MIST);
        button(BACK,"返回 [Esc]",121,751,176);
    }
    private void header(Raid r){
        rect(g,grad(0,c(0x223741),77,DARK),0,0,1440,77);
        rect(g,alpha(GOLD,.75),0,75,1440,2);
        Shape face=cut(18,9,59,59,12),clip=g.getClip();
        g.clip(face);g.drawImage(art.avatars[r.job],18,9,59,59,null);g.setClip(clip);
        line(g,GOLD,1.8f,face);
        boolean titled=r.city.complete(r.map);
        text(g,NAMES[r.job],130,titled?25:37,NUM,21,BONE);
        if(titled){
            if(!ui.reduced)glow(g,132,54,48,alpha(GOLD,.25+.12*Math.sin(ui.clock/400.)));
            text(g,City.TITLE[r.map],132,54,KAI,17,GOLD);
        }
        icon(g,"heart",207,38,1,GOLD);
        text(g,r.hp+" / "+r.maxHp,282,37,UI,21,r.hp*3<=r.maxHp?c(0xff8870):BONE);
        g.drawImage(art.wares[7],357,19,38,38,null);
        text(g,""+r.gold,439,37,NUM,22,GOLD);
        text(g,r.route.danger(),557,52,UI,16,GOLD);
        text(g,"威胁 "+r.route.threat,557,25,UI,19,r.route.threat>=20?c(0xff8870):BONE);
        v.paint.deckButton(676,38);
        text(g,"背包 "+r.used(r.bag)+"/"+r.bagSize+"   保险箱 "+r.used(r.safe)+"/"+r.safeSize,875,37,UI,18,JADE);
        button(BAG,"行囊 [I]",1070,38,130);
        button(GUIDE,"玩法 [H]",1215,38,134);
        button(ABANDON,"放弃",1357,38,105);
        fill(g,alpha(DARK,.89),cut(458,750,506,45,13));
        button(RELICS,r.kit.chosen?"遗物 [K]  "+r.kit.worn.size()+"/6":"遗物三选一 [K]",330,772,198);
        button(SKILLS,"探索牌 [P]",1075,772,180);
        if(r.route.threat>=60)text(g,r.route.warning(),711,772,UI,16,c(0xffaf88));
        else text(g,"已保护 "+r.protectedValue()+" 金      ·      阵亡损失 "+r.risk()+" 金",711,772,UI,18,BONE);
    }
}
