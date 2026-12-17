package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.RoutePaper.*;
import static com.it.zuiwen.ui.Ink.*;

/** 章图只读塔的状态。地图路标、路线卡和数字键共用同一选择顺序。 */
final class TowerView {
    static final int THIRD=134, THIRD_NODE=135;
    private static final Color JADE=c(0x89ddbf),INK=c(0x0c101d),BRASS=c(0xc8a369);
    private static final int CENTER=711;
    private final GamePanel ui;
    private final Art art;
    private int previewRow=-1,previewLane;
    private final int[] reachable=new int[Tower.FLOORS],projection=new int[Tower.FLOORS];
    TowerView(GamePanel ui){this.ui=ui;art=ui.arena.art;}
    static int actionId(int option){return option==2?THIRD:35+option;}
    static int nodeId(int option){return option==2?THIRD_NODE:40+option;}
    void clearPreview(){previewRow=-1;}
    private double time(){return ui.reduced?0:ui.clock;}
    private static Color shade(Chapter chapter){
        return switch(chapter){case BELL->c(0x263331);case FROST->c(0x173a53);case NIGHT->c(0x39263d);};
    }

    void draw(Graphics2D g){
        Tower t=ui.tower;
        Chapter chapter=t.region();
        SceneCache.draw(g,art.maps[chapter.ordinal()],0,0,1440,810);
        rect(g,alpha(INK,.66),0,0,1440,810);
        rect(g,grad(0,INK,152,alpha(INK,0)),0,0,1440,152);
        if(chapter==Chapter.BELL)Skin.sparks(g,time(),0,1390);
        else Stage.weather(g,chapter,time(),670);
        if(t.phase()==Tower.Phase.MAP){
            int row=t.floor()-1,option=focusedOption(t);
            trace(t,reachable,-1);
            trace(t,projection,option);
            map(g,t,row);
            actions(g,t,option);
            header(g,t);
        }else{
            event(g,t);
            ui.nav(g,42,1191,51,"crest","角色 [C]");
            ui.nav(g,4,1357,51,"gear","菜单");
        }
    }

    private static final Shape KEY=ragged(1192,104,222,454,6);
    static final int UP=145,HOME=146,DOWN=147;
    private static final int STEP=110,BASE=693,MAX=205-BASE+Tower.FLOORS*STEP+73;
    private int offset;
    void locate(){offset=0;clearPreview();}
    private int camera(){
        int row=ui.tower.floor()-1;
        int anchor=row>=7?MAX:Math.max(0,(row-1)*STEP);
        return anchor+offset;
    }
    void scroll(int direction){
        if(ui.screen!=GamePanel.Screen.ROUTE||ui.tower.phase()!=Tower.Phase.MAP||
                ui.busy||ui.chronicle.active())return;
        int old=camera();
        if(direction==0)offset=0;
        else offset+=Math.max(0,Math.min(MAX,old+direction*STEP))-old;
        clearPreview();ui.buttons.clear();ui.focus=-1;ui.repaint();
    }
    private void header(Graphics2D g,Tower t){
        var d=t.duel;
        rect(g,grad(0,c(0x223741),77,INK),0,0,1440,77);
        rect(g,alpha(GOLD,.75),0,75,1440,2);
        Shape clip=g.getClip(),frame=cut(15,10,56,56,10);
        g.clip(frame);g.drawImage(art.avatars[d.kit.job.ordinal()],15,10,56,56,null);g.setClip(clip);
        line(g,GOLD,1.5f,frame);
        text(g,d.kit.job.title,111,38,KAI,24,BONE);
        stats(g,172,37);
        g.drawImage(art.wares[7],644,20,36,36,null);
        text(g,""+d.gold,721,37,NUM,19,GOLD);
        ui.button(g,96,843,38,135,"章回录 [J]",false,true);
        if(ui.journal!=null)ui.button(g,CatalogView.OPEN,983,38,123,"典藏 [G]",false,true);
        ui.button(g,80,1118,38,123,"夜市 [B]",false,d.wins>0);
        ui.button(g,42,1255,38,126,"角色 [C]",false,true);
        ui.button(g,4,1378,38,96,"菜单",false,true);
    }
    private int x(int row,int lane){
        if(row<0||row==Tower.FLOORS-1)return CENTER;
        int count=ui.tower.count(row);
        int gap=switch(count){case 5->143;case 4->182;case 3->240;default->330;};
        return CENTER+(2*lane-count+1)*gap/2+(int)(Math.sin((ui.tower.duel.runSeed&63)+row*1.65+lane)*20);
    }
    private int y(int row,int lane){
        return BASE+camera()-(row+1)*STEP+(row==Tower.FLOORS-1?-73:row<0?0:(int)(8*Math.sin(row+lane*2.4)));
    }
    private int focusedOption(Tower t){
        for(int i=0;i<t.routeCount();i++)if(ui.focus==actionId(i))return i;
        return -1;
    }
    void preview(int mx,int my){
        clearPreview();
        if(my<77||my>746)return;
        for(int i=0;i<Tower.FLOORS;i++){
            boolean boss=i==Tower.FLOORS-1;
            for(int j=0;j<ui.tower.count(i);j++)
                if(Math.abs(mx-x(i,j))<=(boss?100:30)&&Math.abs(my-y(i,j))<=(boss?84:30)){
                    previewRow=i;previewLane=j;return;
                }
        }
    }

    // 悬停时单独计算从该节点出发能走到的区域，不推进旅途。
    private void trace(Tower t,int[] masks,int option){
        int row=t.floor()-1;
        java.util.Arrays.fill(masks,0);
        for(int i=0;i<row;i++)masks[i]=1<<t.visited(i);
        if(option>=0)masks[row]=1<<t.lane(option);
        else for(int j=0;j<t.count(row);j++)if(t.canEnter(j))masks[row]|=1<<j;
        for(int i=row+1;i<Tower.FLOORS;i++){
            for(int a=0;a<t.count(i-1);a++)if((masks[i-1]&(1<<a))!=0)
                for(int b=0;b<t.count(i);b++)if(t.linked(i,a,b))masks[i]|=1<<b;
        }
    }

    private void map(Graphics2D g,Tower t,int current){
        Shape clip=g.getClip();
        g.clipRect(0,77,1440,733);
        RoutePaper.clip(g,art,t.region().ordinal(),y(Tower.FLOORS-1,0)-120,y(-1,0)+105);
        for(int i=0;i<Tower.FLOORS;i++){
            int sources=i==0?1:t.count(i-1);
            for(int a=0;a<sources;a++)for(int b=0;b<t.count(i);b++){
                if(i>0&&!t.linked(i,a,b))continue;
                boolean live=(i==0||(reachable[i-1]&(1<<a))!=0)&&(reachable[i]&(1<<b))!=0;
                boolean selected=(i==0||(projection[i-1]&(1<<a))!=0)&&(projection[i]&(1<<b))!=0;
                int ax=x(i-1,a),ay=y(i-1,a),bx=x(i,b),by=y(i,b);
                if(by>810||ay<77)continue;
                Shape path=new CubicCurve2D.Double(ax,ay,ax,ay-45,bx,by+45,bx,by);
                boolean next=i==current,emphasize=live&&selected&&i<=current;
                if(emphasize)line(g,alpha(PAPER,.9),8,path);
                g.setStroke(new BasicStroke(emphasize?4.2f:2.8f,BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND,10,new float[]{5,9},0));
                g.setColor(emphasize?(next?WINE:PEN):alpha(PEN,!live?.16:selected?.60:.32));
                g.draw(path);
            }
        }
        int start=y(-1,0);
        fill(g,PAPER,new Ellipse2D.Double(CENTER-30,start-30,60,60));
        ring(g,CENTER,start,30,PEN);
        RaidStamp.START.draw(g,CENTER,start,1.2,PAPER);
        if(current==0)pointer(g,CENTER,start);
        for(int i=0;i<Tower.FLOORS;i++){
            int cy=y(i,0);
            if(cy< -40||cy>905)continue;
            fill(g,i==current?WINE:alpha(PAPER,.9),cut(286,cy-14,42,28,9));
            number(g,i+1,307,cy,i==current?BONE:PEN);
            for(int j=0;j<t.count(i);j++)node(g,t,i,j);
        }
        g.setClip(clip);
        rect(g,grad(77,alpha(INK,.46),36,alpha(INK,0)),240,77,942,36);
    }

    private static void number(Graphics2D g,int n,int x,int y,Color color){
        g.setFont(font(UI,16));g.setColor(color);
        g.drawString(""+n,x-g.getFontMetrics().stringWidth(""+n)/2,y+6);
    }
    private static void pointer(Graphics2D g,int x,int y){
        Shape p=poly(x-10,y-58,x+10,y-58,x+10,y-51,x+16,y-51,x,y-35,x-16,y-51,x-10,y-51);
        line(g,PEN,4,p);fill(g,c(0xff962c),p);
    }

    private void stats(Graphics2D g,int x,int y){
        var h=ui.d.hero;
        icon(g,"heart",x,y,.94,Arena.TINT[1]);
        text(g,h.HP+" / "+h.maxHP,x+79,y-1,NUM,22,BONE);
        gem(g,x+166,y,10,Arena.TINT[0]);
        text(g,h.mp+" / "+h.maxMP,x+223,y-1,NUM,22,BONE);
        meter(g,x+16,y+16,125,h.HP,h.maxHP,Arena.TINT[1]);
        meter(g,x+184,y+16,79,h.mp,h.maxMP,Arena.TINT[0]);
        icon(g,"sword",x+293,y,.9,GOLD);text(g,""+ui.d.attack(),x+333,y-1,NUM,22,BONE);
        icon(g,"shield",x+390,y,.9,JADE);text(g,""+ui.d.defense(),x+427,y-1,NUM,22,BONE);
    }

    private void meter(Graphics2D g,int x,int y,int w,int current,int max,Color color){
        rect(g,alpha(BONE,.25),x,y,w,3);
        rect(g,color,x,y,(int)Math.round((double)current/max*w),3);
    }

    private void node(Graphics2D g,Tower t,int row,int lane){
        int px=x(row,lane),py=y(row,lane),current=t.floor()-1;
        boolean live=(reachable[row]&(1<<lane))!=0;
        boolean done=live&&row<current,active=live&&row==current;
        boolean boss=row==Tower.FLOORS-1;
        int option=0;
        if(active)while(t.lane(option)!=lane)option++;
        boolean hover=(previewRow==row&&previewLane==lane)||(active&&ui.focus==actionId(option));
        if(active&&py>=(boss?160:112)&&py<=(boss?656:711)){
            int w=boss?204:74,h=boss?170:74;
            ui.buttons.put(nodeId(option),new Rectangle(px-w/2,py-h/2,w,h));
        }
        if(boss){
            RoutePaper.boss(g,art,t.region(),px,py,t.region().nameOfBoss(),hover);
            return;
        }
        var mark=MapMark.of(t.node(row,lane));
        var old=g.getComposite();
        if(!hover&&!live)g.setComposite(AlphaComposite.SrcOver.derive(.34f));
        else if(!hover&&(projection[row]&(1<<lane))==0)g.setComposite(AlphaComposite.SrcOver.derive(.65f));
        int radius=active||done?30:22;
        if(active||hover)glow(g,px,py,55,hover?BONE:GOLD);
        fill(g,hover?BONE:active?c(0xffdf89):PAPER,new Ellipse2D.Double(px-radius,py-radius,2*radius,2*radius));
        if(done||active)ring(g,px,py,radius,done?PEN:WINE);
        if(active){
            line(g,GOLD,3,new Ellipse2D.Double(px-35,py-35,70,70));
            fill(g,WINE,new Ellipse2D.Double(px-41,py-36,24,24));
            number(g,option+1,px-29,py-24,BONE);
        }
        mark.draw(g,px,py,active||done?1.48:1.16);
        if(done&&row==current-1)pointer(g,px,py);
        g.setComposite(old);
    }

    private void actions(Graphics2D g,Tower t,int focus){
        int row=t.floor()-1;
        text(g,t.region().title,121,131,BRUSH,43,BONE);
        text(g,"第 "+t.chapter()+" 章  ·  第 "+t.floor()+" 层",121,181,UI,20,GOLD);
        text(g,"再胜 "+(3-t.duel.wins%3)+" 场可选奖励",121,219,UI,17,JADE);
        for(int i=0;i<t.routeCount();i++){
            var n=t.node(row,t.lane(i));
            int id=actionId(i),y=251+i*130;
            boolean elite=Duel.isElite(n.foe());
            Color accent=elite?c(0xff9882):GOLD;
            var box=cut(16,y,210,116,13);
            fill(g,grad(y,focus==i?c(0x594029):elite?c(0x572438):c(0x203342),116,INK),box);
            line(g,focus==i?BONE:accent,focus==i?2.4f:1.4f,box);
            fill(g,accent,cut(26,y+11,27,27,6));number(g,i+1,39,y+24,INK);
            text(g,n.event()==null?n.name():n.event().title,132,y+26,KAI,23,BONE);
            String detail=n.name(),reward=(elite?"精英  +60":Duel.isBoss(n.foe())?"首领  +80":"普通  +24")+" 金币";
            if(elite&&t.duel.kit.treasure(0)!=null)reward="精英  +60 金 · 装备";
            if(n.event()==null){
                var foe=Duel.opponent(n.foe(),t.duel.wins);
                detail="生命 "+foe.HP+"   攻 "+foe.attack+"   防 "+foe.defense;
            }
            text(g,detail,121,y+61,UI,16,BONE);
            text(g,reward,121,y+91,UI,17,accent);
            ui.buttons.put(id,new Rectangle(16,y,210,116));
        }
        text(g,"点选路标或按数字键",121,677,UI,17,BONE);
        var style=t.duel.kit.style();
        ui.button(g,92,121,746,206,style==Loadout.Style.BASE?"元素觉醒 [V]":style.title+"流派 [V]",false,true);
        fill(g,grad(104,c(0xd6e3d8),454,c(0x91b8b9)),KEY);
        line(g,alpha(PEN,.57),2,KEY);
        g.setFont(font(BRUSH,34));g.setColor(INK);g.drawString("图例",1269,154);
        int cy=195;
        for(var mark:MapMark.values()){
            mark.draw(g,1248,cy,1.05);
            g.setFont(font(UI,19));g.setColor(INK);g.drawString(mark.label,1297,cy+7);
            cy+=40;
        }
        text(g,"累计 "+t.duel.wins+" 胜",1303,604,UI,19,GOLD);
        ui.button(g,UP,1220,668,70,"上",false,camera()<MAX);
        ui.button(g,HOME,1303,668,85,"定位",false,true);
        ui.button(g,DOWN,1386,668,70,"下",false,camera()>0);
        text(g,"滚轮翻图  ·  空格定位",1303,738,UI,17,BONE);
        String hint="沿虚线向上探索，悬停路标查看奇遇和敌人";
        if(focus>=0||previewRow>=0||row==Tower.FLOORS-1){
            int r=focus>=0||previewRow<0?row:previewRow;
            int lane=focus>=0?t.lane(focus):previewRow<0?0:previewLane;
            var n=t.node(r,lane);
            var e=n.event();
            hint=Duel.isBoss(n.foe())?t.region().rule:e==null?n.name()+"    击败后获得 24 金币":
                    e.title+"  "+e.left.replace("  ·  "," ")+" / "+e.right.replace("  ·  "," ")+
                    "   ◆   "+n.name()+(Duel.isElite(n.foe())?"  "+Duel.rule(n.foe()):"");
        }
        int size=18;
        while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(hint)>870)size--;
        int width=g.getFontMetrics(font(UI,size)).stringWidth(hint)+42;
        fill(g,alpha(INK,.9),cut(CENTER-width/2,748,width,46,12));
        text(g,hint,CENTER,770,UI,size,BONE);
    }

    private void event(Graphics2D g,Tower t){
        Tower.Event e=t.current().event();
        Color accent=Chronicle.tint(t.region());
        rect(g,alpha(INK,.53),0,0,1440,810);
        Shape book=cut(82,100,1276,620,32);
        fill(g,grad(100,alpha(shade(t.region()),.66),620,alpha(INK,.95)),book);
        line(g,alpha(DULL,.72),2,book);
        line(g,alpha(GOLD,.26),1,cut(89,107,1262,606,29));
        Shape artFrame=cut(106,124,560,572,23);
        Shape clip=g.getClip();g.clip(artFrame);
        SceneCache.draw(g,art.events[e.ordinal()],100,124,572,572);
        rect(g,grad(576,alpha(INK,0),120,alpha(INK,.51)),106,576,560,120);
        g.setClip(clip);line(g,GOLD,1.5f,artFrame);
        line(g,alpha(BRASS,.56),1,cut(100,118,572,584,26));
        for(int sy:new int[]{-1,1}){
            int y=410+sy*294;
            gem(g,386,y,7,GOLD);
            for(int sx:new int[]{-1,1})gem(g,386+sx*14,y,3,BRASS);
        }
        for(int sy:new int[]{-1,1}){
            Graphics2D leaf=(Graphics2D)g.create();
            leaf.translate(1358,410+sy*310);leaf.scale(-1,-sy);
            fill(leaf,BRASS,poly(0,100,0,31,31,0,116,0,37,5,5,37));
            fill(leaf,GOLD,poly(21,21,74,12,42,20,19,45,13,75));
            gem(leaf,21,21,8,BRASS);gem(leaf,21,21,4,BONE);
            leaf.dispose();
        }
        glow(g,998,241,191,alpha(accent,.09));
        text(g,t.region().title+"   ·   第 "+t.floor()+" 层    ·    旅途奇遇",998,162,UI,21,accent);
        text(g,e.title,998,236,BRUSH,64,BONE);
        Skin.ornament(g,998,292,253);
        text(g,e.story,998,343,KAI,25,BONE);
        Shape ribbon=cut(727,384,542,53,13);
        fill(g,alpha(INK,.54),ribbon);line(g,alpha(BRASS,.29),1,ribbon);
        stats(g,777,411);
        if(t.phase()==Tower.Phase.EVENT){
            ui.button(g,37,998,513,600,"1  "+e.left,true,true);
            ui.button(g,38,998,597,600,"2  "+e.right,true,true);
            text(g,"选择一项，随后迎战"+t.current().name(),998,666,UI,19,Skin.SAND);
        }else{
            text(g,t.result(),998,511,KAI,29,JADE);
            ui.button(g,39,998,605,444,"迎战"+t.current().name(),true,true);
        }
    }
}
