package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.SalvageView.*;
import static com.it.zuiwen.ui.RaidFind.*;

final class SalvagePaint {
    private static final Color BASE=c(0x0c1420),TEAL=c(0x80dfca),DIM=c(0xb6c4cb),WARN=c(0xff9f88);
    private final RaidView v;
    private final GamePanel ui;
    private final Art art;
    private final SalvageView s;
    private Graphics2D g;
    SalvagePaint(SalvageView s,Art art){this.s=s;this.v=s.v;ui=v.ui;this.art=art;}
    private void words(String str,int x,int y,int width,int size,Color color){
        while(size>14&&g.getFontMetrics(font(UI,size)).stringWidth(str)>width)size--;
        int n=str.length();
        while(n>0&&g.getFontMetrics(font(UI,size)).stringWidth(str.substring(0,n))>width)n--;
        if(n<str.length())str=str.substring(0,Math.max(0,n-1))+"…";
        text(g,str,x,y,UI,size,color);
    }
    private void panel(int x,int y,int w,int h,Color color,double light){
        var b=cut(x,y,w,h,10);
        fill(g,alpha(BASE,.97),b);
        fill(g,grad(y,alpha(color,light),h,alpha(color,.015)),b);
        line(g,alpha(color,light>.2?.93:.45),light>.2?2:1.2f,b);
    }
    private boolean hit(int id,int x,int y,int w,int h){
        if(id<0)return false;
        ui.buttons.put(id,new Rectangle(x,y,w,h));return ui.focus==id;
    }
    private void button(int id,String label,int x,int y,int w,Color color){
        boolean hot=hit(id,x-w/2,y-22,w,44);
        panel(x-w/2,y-22,w,44,id<0?DIM:color,hot?.29:id<0?.02:.12);
        words(label,x,y,w-18,19,id<0?alpha(DIM,.68):hot?BONE:color);
    }
    private void iconFor(RaidItem item,int x,int y,int d){
        iconFor(g,art,v.r.job,item,x,y,d);
    }
    static void iconFor(Graphics2D g,Art art,int job,RaidItem item,int x,int y,int d){
        Color color=COLOR[tier(item)];
        if(item.kind.equals("treasure")){
            RelicIcon.draw(g,item,x,y,d,color);return;
        }
        BufferedImage img=switch(item.kind){
            case "card" -> art.smallCard(item.code,job);
            case "potion" ->art.wares[6];
            case "sword" ->art.treasures[0];
            case "armor" ->art.treasures[2];
            case "charm" ->art.treasures[4];
            case "key" ->art.treasures[6];
            case "pack" ->art.chest;
            default -> art.seal;
        };
        if(item.card()){
            Shape clip=g.getClip();
            int w=d*4/5;
            Shape border=cut(x-w/2,y-d/2,w,d,6);
            g.clip(border);
            int width=(int)Math.ceil(d*img.getWidth()/(double)img.getHeight());
            // 竖版拾取框以脸部为中心，避免冲刺和侧身施法的角色被裁掉。
            double focus=switch(item.code%100){
                case 0 -> job==2?.34:.55;
                case 2,3 -> .63;
                case 8,11,22 -> .34;
                case 18,20,24 -> .39;
                default -> .5;
            };
            int offset=Math.max(w/2,Math.min(width-w/2,(int)(width*focus)));
            g.drawImage(img,x-offset,y-d/2,width,d,null);
            g.setClip(clip);line(g,color,2,border);
        }else g.drawImage(img,x-d/2,y-d/2,d,d,null);
    }
    private void board(boolean safe){
        Color accent=safe?TEAL:GOLD;
        int cx=safe?704:317;
        text(g,(safe?"保险箱":"行囊")+"    "+v.r.used(safe?v.r.safe:v.r.bag)+" / "+s.cap(safe),cx,206,KAI,28,accent);
        for(int i=0;i<s.cap(safe);i++){
            var box=s.cell(safe,i);
            panel(box.x+2,box.y+2,box.width-4,box.height-4,accent,.04);
            gem(g,(int)box.getCenterX(),(int)box.getCenterY(),4,alpha(accent,.24));
        }
        if(!s.packed)return;
        for(var item:s.contents(safe)){
            Rectangle b=s.bounds(safe,item);
            Color rim=COLOR[tier(item)];
            int center=(int)b.getCenterX(),cy=(int)b.getCenterY();
            boolean chosen=item.id==s.selected;
            panel(b.x+3,b.y+3,b.width-6,b.height-6,rim,chosen?.34:.16);
            if(chosen)line(g,BONE,1.6f,cut(b.x+7,b.y+7,b.width-14,b.height-14,7));
            iconFor(item,center,cy-9,Math.min(b.width-20,Math.min(122,b.height-33)));
            words(name(item),center,b.y+b.height-19,b.width-19,16,rim);
        }
    }
    private void actions(int first,int x,int y,int step){
        for(int i=first;i<v.actions.size();i++){
            var a=v.actions.get(i);
            String label=a.operation();
            int cx=x+(i-first)%2*step;
            int cy=y+(i-first)/2*61;
            if(a.run()==null){
                panel(cx-step/2+6,cy-24,step-12,48,DIM,.06);
                words(label,cx,cy-10,step-26,16,DIM);
                words(a.detail(),cx,cy+10,step-26,14,WARN);
            }else button(FIRST+i,label,cx,cy,step-12,
                    a.label().startsWith("丢弃")||a.label().startsWith("放弃")?WARN:TEAL);
        }
    }
    void drawGrid(Graphics2D canvas){
        g=canvas;
        panel(42,161,800,543,GOLD,.05);panel(859,161,535,543,GOLD,.06);
        rect(g,alpha(GOLD,.24),577,193,1,481);
        board(false);board(true);
        button(FIRST,"一键整理",221,670,179,GOLD);
        button(ROTATE,"旋转 [R]",415,670,173,BONE);
        words("阵亡保留",704,666,221,19,TEAL);
        RaidItem item=s.selectedItem();
        if(item!=null){
            Color rim=COLOR[tier(item)];
            glow(g,1126,272,154,alpha(rim,.26));
            iconFor(item,1126,267,129);
            text(g,name(item),1126,370,KAI,32,rim);
            words(QUALITY[tier(item)]+"   ·   "+appraisal(item),1126,415,490,20,GOLD);
            RaidText.effect(g,item.effect(),1126,460,484,50,19,true);
            rule(g,1126,497,153);
            actions(1,1004,558,245);
            words(v.r.safe.contains(item)?"已保护  ·  取出后才能使用":item.insured?"已投保":"未保护  ·  阵亡掉落",1126,672,481,18,v.r.safe.contains(item)||item.insured?TEAL:WARN);
        }else{
            icon(g,"shield",1126,364,3.5,GOLD);
            text(g,"行囊空空",1126,457,KAI,35,BONE);
            words("试试在物资房搜索书架和贵族柜",1126,515,490,21,DIM);
        }
        if(s.drag&&s.moved&&item!=null){
            boolean safe=s.locate(true,s.x,s.y)>=0;
            int p=s.drop(safe);
            boolean allowed=RaidGrid.place(v.r,s.selected,safe,p,s.turn,false);
            if(p>=0){
                var cell=s.cell(safe,p);
                int w=RaidGrid.w(item.size,s.turn);
                fill(g,alpha(allowed?TEAL:WARN,.47),cut(cell.x,cell.y,cell.width*w,cell.height*item.size/w,7));
            }
            iconFor(item,s.x,s.y,68);
        }
        g=null;
    }
    void drawSearch(Graphics2D canvas){
        g=canvas;
        var m=v.r.route;
        if(m.remaining()==0)containers(m);
        else contents(m);
        g=null;
    }
    private void containers(RaidRoute m){
        panel(46,115,395,567,GOLD,.06);
        text(g,m.title.equals("锁门")?"封印宝库":"物资搜寻",244,173,BRUSH,46,GOLD);
        rule(g,244,215,139);
        glow(g,244,352,177,alpha(GOLD,.24));
        g.drawImage(art.chest,117,235,255,255,null);
        text(g,"免费搜索   "+m.freeSearches()+" / 3"+(m.bonusSearch()?"  + 1":""),244,514,KAI,27,TEAL);
        words("满 20 威胁后将出现追猎战",244,560,353,19,DIM);
        int n=v.actions.size()-1;
        button(FIRST+n,"离开房间",244,627,252,GOLD);
        for(int i=0;i<n;i++){
            var a=v.actions.get(i);int x=472+i%2*469,y=115+i/2*196;
            boolean done=a.run()==null;
            boolean hot=!done&&hit(FIRST+i,x,y,449,175);
            Color col=done?DIM:a.label().contains("保险箱")?WARN:GOLD;
            panel(x,y,449,175,col,hot?.25:done?.01:.09);
            String name=a.label().substring(a.label().indexOf("·")+1).trim();
            if(name.equals("书架"))icon(g,"book",x+79,y+86,2.8,col);
            else if(name.equals("药箱"))g.drawImage(art.wares[6],x+24,y+34,108,108,null);
            else g.drawImage(name.equals("保险箱")?art.seal:art.chest,x+20,y+32,114,114,null);
            text(g,a.label(),x+270,y+60,KAI,31,col);
            words(a.detail(),x+270,y+115,300,19,done?DIM:BONE);
        }
    }
    private void contents(RaidRoute m){
        int n=m.remaining(),total=0;
        for(int i=0;i<s.shown;i++)total+=m.find(i).value;
        if(s.scanning())ui.buttons.keySet().removeIf(id->id!=DECK);
        panel(46,112,722,580,GOLD,.055);
        text(g,m.container==null?"战利品":m.container,407,169,BRUSH,44,GOLD);
        words(s.scanning()?"正在搜索  "+s.shown+" / "+n:"剩余 "+n+" 件    ·    合计 "+total+" 金",407,221,611,21,BONE);
        int w=162;
        for(int i=0;i<n;i++){
            int x=407-n*w/2+i*w+5;
            if(i<s.shown){
                RaidItem item=m.find(i);
                Color rim=COLOR[tier(item)];
                boolean hot=!s.scanning()&&hit(PICK+i,x,274,152,205);
                panel(x,274,152,205,rim,s.pick==i||hot?.28:.1);
                iconFor(item,x+76,341,92);
                words(name(item),x+76,412,139,19,rim);
                words(item.value+" 金",x+76,448,140,19,BONE);
                if(i==s.pick)gem(g,x+76,274,8,GOLD);
            }else{
                panel(x,274,152,205,DIM,.04);
                text(g,"?",x+76,378,NUM,54,DIM);
                if(i==s.shown)rect(g,GOLD,x+5,289+(int)((ui.clock-s.start)%460)*175/460,142,2);
            }
        }
        double progress=s.scanning()?clamp((double)(ui.clock-s.start)/s.length(n)):1;
        rect(g,BASE,101,546,612,9);
        rect(g,TEAL,101,546,(int)(612*progress),9);
        words(s.scanning()?"搜索中   "+(int)(100*progress)+"%":"点选物品查看估价",407,587,560,20,TEAL);
        if(s.scanning())button(SKIP,"跳过 [空格]",407,641,229,GOLD);
        else words("放入背包后，按 I 可整理物品",407,640,603,19,DIM);
        panel(793,112,600,580,GOLD,.06);
        if(s.shown==0){
            icon(g,"crest",1093,335,3.8,DULL);
            text(g,"等待鉴定",1093,480,KAI,31,GOLD);
            return;
        }
        int idx=s.scanning()?s.shown-1:s.pick;
        RaidItem item=m.find(idx);int rank=tier(item);
        Color col=COLOR[rank];
        glow(g,1093,288,202,alpha(col,.31));
        if(rank>=4)burst(rank,1093,295);
        iconFor(item,1093,284,173);
        words(QUALITY[rank],1093,153,455,23,col);
        text(g,name(item),1093,422,KAI,36,col);
        words(appraisal(item),1093,474,542,23,GOLD);
        RaidText.effect(g,item.card()?item.profession()+"  ·  "+RaidCards.cost(item.code)+" 费    "+item.effect():item.effect(),
                1093,522,536,52,19,true);
        if(!s.scanning())actions(0,955,586,276);
    }
    private void burst(int rank,int x,int y){
        double age=ui.reduced?1:clamp((ui.clock-s.flash)/1050.);
        var t=(Graphics2D)g.create();t.translate(x,y);
        double phase=ui.reduced?0:ui.clock/2700.;
        for(int i=0;i<36;i++){
            t.rotate(Math.PI/18);
            Color c=rank==6?Color.getHSBColor((float)(i/36.+phase),.64f,1):COLOR[rank];
            int reach=(int)(108+25*Math.sin(i*13+phase*7)+32*(1-age));
            if(rank==4&&i%2==0)fill(t,alpha(c,.46),poly(-4,67,0,reach,4,67));
            if(rank==5)line(t,alpha(c,.65),2,new Line2D.Double(0,82,0,reach));
            if(rank==6)fill(t,alpha(c,.34),poly(-7,84,0,reach,7,84));
            if(i%3==0)gem(t,0,reach,3,c);
        }
        if(rank==5)line(t,alpha(WARN,.75),2,new Ellipse2D.Double(-102,-102,204,204));
        t.dispose();
    }
}
