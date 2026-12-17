package com.it.zuiwen.ui;

import com.it.zuiwen.db.Career.Catalog;
import com.it.zuiwen.db.Career.Results;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Locale;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.Loadout.*;

/** 只读图鉴。只使用账号记录和离线图集，翻阅时不触碰对局或掉落随机数。 */
final class CatalogView {
    static final int OPEN=101, EXIT=102, RELOAD=103;
    private static final int TAB=104,GROUP=107,CELL=111,SEAL=18;
    private static final int[][] FOES={{0,1,2,3,5,6,7,8,9,4,10,11},{0,1,2,3},{5,6,7,8,9},{4,10,11}};
    private static final int[][] GEAR={{0,1,12,13,2,3,14,15,4,5,16,17},{6,7,8,9,10,11,SEAL}};
    private static final String[][] GROUPS={{"全部","普通","精英","首领"},{"穿戴装备","遗物"}};
    private static final String[] TABS={"怪物图鉴","装备图鉴","数据统计"};
    private static final Color INK=c(0x0b101b),JADE=c(0x8ee5c7),FIRE=c(0xff9669),DIM=c(0xabb2c0);
    private final GamePanel ui;
    private final Art art;
    Catalog data;
    int tab,group,index;
    private long changed;
    CatalogView(GamePanel ui){this.ui=ui;art=ui.arena.art;}
    void reset(){
        tab=group=index=0;changed=ui.clock;
        if(ui.tower!=null&&ui.tower.phase()==Tower.Phase.BATTLE&&ui.screen==GamePanel.Screen.CATALOG){
            for(int j=0;j<FOES[0].length;j++)if(FOES[0][j]==ui.d.foe)index=j;
        }
    }
    private int[] ids(){return tab==0?FOES[group]:GEAR[group];}
    void key(int k){
        if(k==KeyEvent.VK_F5||data==null&&k==KeyEvent.VK_ENTER){ui.activate(RELOAD);return;}
        if(data==null)return;
        if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3){choose(TAB+k-KeyEvent.VK_1);return;}
        if(k==KeyEvent.VK_TAB){choose(TAB+(tab+1)%3);return;}
        if(tab==2)return;
        if(k==KeyEvent.VK_F){choose(GROUP+(group+1)%GROUPS[tab].length);return;}
        int n=ids().length;
        int next=switch(k){
            case KeyEvent.VK_LEFT -> (index+n-1)%n;
            case KeyEvent.VK_RIGHT -> (index+1)%n;
            case KeyEvent.VK_UP -> index>=4?index-4:index+4*((n-1-index)/4);
            case KeyEvent.VK_DOWN -> index+4<n?index+4:index%4;
            default -> -1;
        };
        if(next>=0)choose(CELL+next);
    }
    void choose(int id){
        if(data==null)return;
        if(id>=TAB&&id<TAB+3){tab=id-TAB;group=index=0;}
        else if(tab<2&&id>=GROUP&&id<GROUP+GROUPS[tab].length){group=id-GROUP;index=0;}
        else if(tab<2&&id>=CELL&&id<CELL+ids().length)index=id-CELL;
        else return;
        ui.focus=-1;ui.buttons.clear();changed=ui.clock;
        ui.sound.play(Sound.Cue.PICK);ui.repaint();
    }
    private static String keyFor(int i){return i==SEAL?"SEAL":Item.values()[i].name();}
    private Results record(int i){return data.foes().getOrDefault(Duel.foeName(i),Results.NONE);}
    private boolean seen(int i){return data.entries().containsKey("FOE_"+i)||record(i).fights()>0;}
    private boolean known(int i){return tab==0?seen(i):data.entries().containsKey(keyFor(i));}
    private Color hue(int i){
        if(tab==0)return Duel.isBoss(i)?Chronicle.tint(Chapter.fromBoss(i)):Duel.isElite(i)?FIRE:JADE;
        return group==1?GOLD:MarketView.quality(Item.values()[i]);
    }
    private String title(int i){return tab==0?Duel.foeName(i):i==SEAL?"余辉印":Item.values()[i].title;}
    private BufferedImage image(int i){
        return tab==0?art.bodies[Duel.sprite(i)]:i==SEAL?art.seal:art.treasures[i];
    }
    private void sprite(Graphics2D g,int i,int x,int base,int width,int height,double opacity){
        BufferedImage pic=image(i);
        double scale=Math.min((double)width/pic.getWidth(),(double)height/pic.getHeight());
        int w=(int)(pic.getWidth()*scale),h=(int)(pic.getHeight()*scale);
        var before=g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive((float)opacity));
        g.drawImage(pic,x-w/2,base-h,w,h,null);
        g.setComposite(before);
    }
    private void fit(Graphics2D g,String s,int x,int y,int w,int size,Color color){
        while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(s)>w)size--;
        text(g,s,x,y,UI,size,color);
    }
    void draw(Graphics2D g){
        SceneCache.draw(g,art.climb,0,0,1440,810);
        rect(g,grad(0,alpha(INK,.77),620,alpha(INK,.97)),0,0,1440,810);
        Skin.sparks(g,ui.reduced?0:ui.clock,0,1390);
        icon(g,"book",84,66,1.7,GOLD);
        text(g,"旅人典藏",244,63,BRUSH,55,BONE);
        Skin.ornament(g,217,111,168);
        for(int i=0;i<3;i++)ui.button(g,TAB+i,550+322*i,67,264,(i+1)+"   "+TABS[i],tab==i,data!=null);
        ui.button(g,EXIT,172,757,220,"返回  [Esc]",false,!ui.busy);
        if(data==null){
            icon(g,"book",720,320,2.5,GOLD);
            fit(g,ui.busy?"正在翻阅典藏…":ui.message,720,414,1130,25,BONE);
            if(!ui.busy)ui.button(g,RELOAD,720,505,266,"重试  [Enter]",true,true);
            return;
        }
        ui.button(g,RELOAD,1272,757,210,"刷新  [F5]",false,true);
        if(tab==2)statistics(g);
        else{
            grid(g);detail(g,ids()[index]);
            text(g,"方向键选取    ·    F 切换分类    ·    Tab 切换图鉴    ·    G 返回",710,757,UI,19,Skin.SAND);
        }
    }
    private void grid(Graphics2D g){
        String[] labels=GROUPS[tab];
        int w=tab==0?126:195;
        for(int j=0;j<labels.length;j++){
            int id=GROUP+j,x=62+j*w;
            ui.buttons.put(id,new Rectangle(x,133,w-9,52));
            if(j==group){
                fill(g,alpha(GOLD,.14),cut(x,133,w-9,49,7));
                rect(g,GOLD,x+5,181,w-19,2);
            }
            text(g,labels[j],x+(w-9)/2,158,UI,22,j==group?GOLD:ui.focus==id?Color.WHITE:Skin.SAND);
        }
        int total=0;
        for(int i:ids())if(known(i))total++;
        text(g,"已收录   "+total+" / "+ids().length,663,158,UI,21,JADE);
        for(int j=0;j<ids().length;j++){
            int i=ids()[j],id=CELL+j,x=62+j%4*179,y=203+j/4*171;
            boolean got=known(i),selected=j==index;
            Color tint=hue(i);
            ui.buttons.put(id,new Rectangle(x,y,164,155));
            double hot=ui.hot(id);
            Shape box=cut(x,y,164,155,13);
            fill(g,grad(y,selected?c(0x523b2c):got?c(0x263645):c(0x202636),155,INK),box);
            if(hot>0)fill(g,alpha(GOLD,hot*.12),box);
            line(g,selected?GOLD:hot>.18?BONE:alpha(got?tint:DIM,got?.6:.32),selected?2.6f:1.15f,box);
            if(selected)line(g,alpha(GOLD,.45),1,cut(x+5,y+5,154,145,9));
            if(got||selected)glow(g,x+82,y+65,68,alpha(tint,.21));
            sprite(g,i,x+82,y+112,125,97+(int)(5*hot),got?1:.40);
            if(got){
                gem(g,x+18,y+19,6,JADE);
                if(tab==1&&group==0){
                    int level=data.entries().get(keyFor(i));
                    if(level>0)text(g,"+"+level,x+136,y+22,NUM,18,GOLD);
                }
            }
            if(tab==0&&Duel.isBoss(i))icon(g,"crown",x+138,y+22,.77,GOLD);
            text(g,title(i),x+82,y+131,UI,20,selected?BONE:got?tint:DIM);
        }
        if(ids().length<=8){
            int y=ids().length<=4?491:612;
            Skin.ornament(g,410,y,238);
            text(g,tab==0?"进入战斗即可收录，结算后记录胜负":"获得后自动生效，跨局保留图鉴记录",410,y+50,UI,21,Skin.SAND);
        }
    }
    private void detail(Graphics2D g,int i){
        int cx=1094;
        boolean got=known(i);
        Color tint=hue(i);
        Chapter region=tab==0&&Duel.isBoss(i)?Chapter.fromBoss(i):Chapter.BELL;
        Shape box=cut(808,133,572,567,22),clip=g.getClip();
        g.clip(box);fill(g,INK,box);
        g.drawImage(tab==0?art.stages[region.ordinal()]:art.climb,769,131,655,325,null);
        rect(g,grad(133,alpha(INK,.52),300,INK),808,133,572,325);
        glow(g,cx,282,200,alpha(tint,.22));
        for(int r:new int[]{110,122})line(g,alpha(tint,.40),1,new Ellipse2D.Double(cx-r,277-r,r*2,r*2));
        for(int j=0;j<12;j++){
            double a=j*Math.PI/6;
            gem(g,cx+(int)(122*Math.cos(a)),277+(int)(122*Math.sin(a)),j%3==0?6:3,tint);
        }
        int offset=ui.reduced?0:(int)(14*(1-clamp((ui.clock-changed)/220.)));
        sprite(g,i,cx,tab==0?389+offset:367+offset,tab==0?291:185,tab==0?224:185,got?1:.74);
        g.setClip(clip);
        line(g,alpha(tint,.75),1.6f,box);
        line(g,alpha(tint,.22),1,cut(815,140,558,553,16));
        int no=1;
        int[] order=tab==0?FOES[0]:GEAR[group];
        for(int entry:order){if(entry==i)break;no++;}
        text(g,"Nº  "+(no<10?"0":"")+no,875,176,NUM,21,GOLD);
        text(g,got?"已收录":tab==0?"未遭遇":"未获得",1310,176,UI,19,got?JADE:BONE);
        text(g,title(i),cx,427,BRUSH,49,BONE);
        Skin.ornament(g,cx,466,215);
        if(tab==0)monster(g,i,tint);
        else item(g,i,tint);
    }
    private void monster(Graphics2D g,int i,Color tint){
        var enemy=Duel.opponent(i,0);
        String zone=Duel.isBoss(i)?Chapter.fromBoss(i).title+"  ·  第 10 层":Duel.isElite(i)?"精英  ·  第 2、5、8 层":"普通  ·  各章常规路线";
        String rule=switch(i){
            case 0 -> "猛击使用 150% 攻击力";
            case 1 -> "快速攻击以一半攻击力连续打击两次";
            case 2 -> "防御姿态使下一回合受到的直接伤害减半";
            case 3 -> "火球术使用 180% 攻击力";
            case Duel.BOSS -> "蓄力后重击，半血后威力提高 20%";
            case Duel.QUEEN -> "霜镜减伤一半，冰棱扣蓝 5，狂怒后扣 10";
            case Duel.DRAGON -> "聚能时用攻击技能削弱吐息，龙噬会吸血";
            default -> enemy.skill+"   ·   "+Duel.rule(i);
        };
        text(g,zone+"     /     "+(Duel.isBoss(i)?80:Duel.isElite(i)?60:24)+" 金币",1094,498,UI,20,tint);
        text(g,"基础生命 "+enemy.maxHP+"     攻击 "+enemy.attack+"     防御 "+enemy.defense,1094,541,UI,20,Skin.SAND);
        fit(g,rule,1094,586,514,22,BONE);
        Results r=record(i);
        String history=r.fights()==0?(seen(i)?"已遭遇，尚无结算明细":"进入战斗后收录") :
            r.wins()+" 胜   "+(r.fights()-r.wins())+" 负     ·     "+(r.fastest()>0?"最快 "+r.fastest()+" 回合取胜":"尚未击败");
        footer(g,history);
    }
    private void item(Graphics2D g,int i,Color tint){
        Item item=i==SEAL?null:Item.values()[i];
        String slot=group==1?"遗物   ·   自动生效":item.quality()+"   ·   "+SLOTS[item.slot()];
        String source=i==SEAL?"狐商夜市花费 150 金币购买":group==1?"单局第 2、5、8、10、12、15 胜随机获得":
            i>=12?"击败精英，或在夜市花 80 金币购买神秘装备":switch(item.slot()){
                case 0 -> "单局第 1、5 胜各获得一件常规武器";
                case 1 -> "单局第 2、7 胜各获得一件常规护甲";
                default -> "单局第 4、8 胜各获得一件常规饰品";
            };
        text(g,slot,1094,498,UI,21,tint);
        fit(g,i==SEAL?"进食时额外回复 5 蓝量":item.effect,1094,541,513,24,BONE);
        fit(g,source,1094,586,518,21,Skin.SAND);
        String note;
        if(group==1)note=known(i)?"已收入典藏   ·   无需占用穿戴位置":"首次获得后点亮遗物";
        else{
            int level=data.entries().getOrDefault(keyFor(i),-1);
            String bonus=switch(item.slot()){case 0->"攻击 +1";case 1->"防御 +1";default->"恢复技能治疗 +2";};
            note=(level<0?"可强化至 +3":"历史最高 +"+level+" / +3")+"     ·     每级"+bonus;
        }
        footer(g,note);
    }
    private void footer(Graphics2D g,String label){
        fill(g,alpha(JADE,.065),cut(839,622,510,54,9));
        fit(g,label,1094,649,496,20,JADE);
    }
    private static String rate(Results r){
        return r.fights()==0?"—":String.format(Locale.ROOT,"%.1f%%",100.0*r.wins()/r.fights());
    }
    private void statistics(Graphics2D g){
        var all=data.total();
        var career=data.career();
        Shape box=cut(60,142,505,550,23),old=g.getClip();
        g.clip(box);
        g.drawImage(art.climb,-289,142,990,556,null);
        fill(g,grad(142,alpha(INK,.49),320,INK),box);
        g.setClip(old);line(g,alpha(GOLD,.67),1.5f,box);
        fit(g,ui.player+"    /    旅途总览",312,188,435,23,BONE);
        int cx=312,cy=339;
        double fraction=all.fights()==0?0:(double)all.wins()/all.fights();
        var circle=new Ellipse2D.Double(cx-107,cy-107,214,214);
        fill(g,alpha(INK,.9),circle);
        line(g,all.fights()>0?FIRE:alpha(DIM,.42),11,circle);
        if(fraction>0)line(g,JADE,11,new Arc2D.Double(cx-107,cy-107,214,214,90,-360*fraction,Arc2D.OPEN));
        line(g,alpha(GOLD,.5),1,new Ellipse2D.Double(cx-96,cy-96,192,192));
        text(g,"战斗胜率",cx,cy-30,UI,21,Skin.SAND);
        text(g,rate(all),cx,cy+18,NUM,41,BONE);
        if(all.fights()==0)text(g,career.total()>0?"旧档无明细，下场战斗后开始统计":"完成首场战斗后查看统计",cx,493,UI,21,Skin.SAND);
        else{
            fit(g,all.wins()+" 胜",217,492,165,23,JADE);
            fit(g,(all.fights()-all.wins())+" 负",407,492,165,23,FIRE);
            gem(g,cx,492,5,DULL);
        }
        Skin.ornament(g,cx,534,205);
        String[] labels={"单局最高","累计胜场","击败首领"};
        long[] values={career.best(),career.total(),career.bosses()};
        for(int j=0;j<3;j++){
            int x=157+155*j;
            text(g,labels[j],x,578,UI,20,Skin.SAND);
            fit(g,""+values[j],x,630,142,31,GOLD);
        }
        String[] summary={"已结算战斗","场均回合","最快取胜","击败精英"};
        long elite=0;
        for(int foe:FOES[2])elite+=record(foe).wins();
        String[] counts={all.fights()+" 场",all.fights()==0?"—":String.format(Locale.ROOT,"%.1f",(double)all.rounds()/all.fights()),
                         all.fastest()==0?"—":all.fastest()+" 回合",elite+" 次"};
        for(int i=0;i<4;i++){
            int x=693+194*i;
            text(g,summary[i],x,165,UI,20,Skin.SAND);
            fit(g,counts[i],x,215,177,29,GOLD);
        }
        header(g,273,"职业战绩");
        for(var job:Job.values()){
            int i=job.ordinal();
            row(g,art.avatars[i],job.title,data.jobs().getOrDefault(job.name(),Results.NONE),323+55*i);
        }
        header(g,494,"首领战绩");
        for(int j=0;j<3;j++){
            int i=FOES[3][j];
            row(g,art.bodies[Duel.sprite(i)],Duel.foeName(i),record(i),545+j*56);
        }
        text(g,"胜率与回合数只统计有战绩明细的对局，同局同层相同结果只计一次",717,756,UI,19,Skin.SAND);
    }

    private void header(Graphics2D g,int y,String heading){
        rect(g,alpha(GOLD,.24),600,y+22,776,1);
        text(g,heading,687,y,KAI,26,GOLD);
        text(g,"胜 / 负",878,y,UI,18,Skin.SAND);
        text(g,"胜率",1115,y,UI,18,Skin.SAND);
        text(g,"最快取胜",1313,y,UI,18,Skin.SAND);
    }
    private void row(Graphics2D g,BufferedImage pic,String name,Results r,int y){
        Shape port=cut(605,y-23,46,46,8),clip=g.getClip();
        fill(g,c(0x30303d),port);g.clip(port);
        g.drawImage(pic,605,y-23,46,46,null);g.setClip(clip);
        line(g,alpha(GOLD,.5),1,port);
        text(g,name,719,y,UI,20,BONE);
        fit(g,r.wins()+" / "+(r.fights()-r.wins()),878,y,166,20,BONE);
        rect(g,alpha(DIM,.25),988,y-4,170,8);
        if(r.fights()>0)rect(g,JADE,988,y-4,(int)Math.round(170.0*r.wins()/r.fights()),8);
        text(g,rate(r),1204,y,NUM,18,r.fights()==0?DIM:JADE);
        text(g,r.fastest()==0?"—":r.fastest()+" 回合",1313,y,UI,18,Skin.SAND);
    }
}
