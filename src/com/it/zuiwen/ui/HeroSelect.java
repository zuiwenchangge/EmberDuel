package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.Loadout.*;

/** 同一张选人画面，经典旅途预览觉醒，远征使用营地的实际选项。 */
final class HeroSelect {
    static final int FACE=140,PREV_STYLE=143,NEXT_STYLE=144;
    static boolean isFace(int id){return id>=FACE&&id<FACE+3;}
    private static final Color INK=c(0x120f1a),SUN=c(0xffdb69),SKY=c(0x83e3ff);
    static final String[] NAMES={"GPT","Claude","Gemini"};
    private static final String[] TITLES={"龙姬","大小姐","星术师"};
    static final String[] TALENTS={"龙鳞守护","三重奏","星轨共鸣"};
    private static final String[][] STORY={
        {"守桥的白龙有一条规矩，过桥要讲一个故事。","听到第一千个故事时，她决定亲自去看看。"},
        {"她从藏书阁偷走了一本没有结局的禁书。","每到午夜，书页上就会浮现她明天的行踪。"},
        {"她在星图上发现了一颗逆行的星。","为了追上它，她给自己的座椅施了浮空术。"}
    };
    private static final int[] RELIC={2,6,4};
    private final GamePanel ui;
    private final Art art;
    private final Raid raid;
    private final Graphics2D g;
    private final int index;
    private final Job job;

    private HeroSelect(Graphics2D g,GamePanel ui,RaidView view){
        this.ui=ui;this.g=g;art=ui.arena.art;
        raid=view==null?null:view.r;
        index=raid==null?ui.job.ordinal():raid.job;
        job=Job.values()[index];
    }
    static void draw(Graphics2D canvas,GamePanel ui,RaidView raid){
        var g=(Graphics2D)canvas.create();
        new HeroSelect(g,ui,raid).paint();
        g.dispose();
    }
    private void paint(){
        SceneCache.draw(g,art.selection[index],0,0,1440,810);
        rect(g,grad(0,alpha(INK,.61),110,alpha(INK,0)),0,0,1440,110);
        if(raid!=null)rect(g,new GradientPaint(0,0,alpha(INK,.48),810,0,alpha(INK,0)),0,0,810,810);
        rect(g,grad(652,alpha(INK,0),158,alpha(INK,.52)),0,652,1440,158);
        if(raid!=null)camp();
        bio();
        if(raid==null)switcher();
        else{
            fill(g,alpha(INK,.72),cut(492,567,456,56,12));
            text(g,"选择角色    ›    初始牌    ›    出发准备",720,595,UI,21,SUN);
        }
        for(int i=0;i<3;i++)face(i);
        ribbon(false,raid==null?5:BACK);
        ribbon(true,raid==null?43+index:PICK_HERO);
    }
    private boolean hit(int id,int x,int y,int w,int h){
        if(id<0)return false;
        ui.buttons.put(id,new Rectangle(x,y,w,h));return ui.focus==id;
    }
    private int left(String s,int x,int y,String family,int size,Color tint){
        int width=g.getFontMetrics(font(family,size)).stringWidth(s);
        text(g,s,x+width/2,y,family,size,tint);
        return x+width;
    }
    private void bio(){
        int x=index==2?65:107,y=218;
        Shape panel=cut(x,y,538,303,21);
        fill(g,grad(y,alpha(INK,.71),303,alpha(INK,.82)),panel);
        int tx=x+34;
        int end=left(NAMES[index],tx,y+49,NUM,51,SUN);
        end=left(TITLES[index],end+10,y+50,KAI,48,SUN);
        gem(g,end+20,y+51,4,GOLD);
        left(job.title,end+37,y+51,UI,20,BONE);
        int hp=raid==null?job.hp:raid.startingHealth();
        icon(g,"heart",tx+13,y+99,.94,GOLD);
        left(hp+" / "+hp,tx+37,y+98,NUM,22,c(0xff8979));
        if(raid==null){
            icon(g,"sword",tx+167,y+98,.92,GOLD);
            left(""+job.atk,tx+190,y+98,NUM,22,SUN);
            gem(g,tx+265,y+99,10,SKY);
            left(""+job.mp,tx+286,y+98,NUM,22,SKY);
        }else{
            g.drawImage(art.wares[7],tx+169,y+81,34,34,null);
            left(""+(raid.carry+raid.city.bonusGold(raid.map)),tx+211,y+98,NUM,22,SUN);
            left(raid.title(index)+" · "+raid.xp[index]+" 经验",tx+294,y+98,UI,18,SKY);
        }
        left(STORY[index][0],tx,y+144,UI,20,BONE);
        left(STORY[index][1],tx,y+175,UI,20,BONE);
        rect(g,new GradientPaint(tx,0,alpha(GOLD,.6f),tx+475,0,alpha(GOLD,0)),tx,y+201,475,1);
        g.drawImage(raid==null?art.treasures[index==0?0:RELIC[index]]:art.talents[index],tx-7,y+216,65,65,null);
        String skill=raid==null?job.skill(0).title:TALENTS[index];
        String detail=raid==null?job.skill(0).description:raid.talent();
        left(skill,tx+69,y+232,KAI,26,SUN);
        left(detail,tx+69,y+266,UI,18,BONE);
    }
    private void switcher(){
        var style=Style.of(job,ui.heroView.previewStyle);
        String title="觉醒预览 · "+style.title,desc=style.rule;
        int prev=PREV_STYLE,next=NEXT_STYLE;
        fill(g,alpha(INK,.79),cut(456,550,528,89,13));
        icon(g,"crest",499,594,1.5,SUN);
        left(title,542,577,KAI,25,SUN);
        int size=18;
        while(size>14&&g.getFontMetrics(font(UI,size)).stringWidth(desc)>423)size--;
        left(desc,542,612,UI,size,BONE);
        for(int s:new int[]{-1,1}){
            int x=720+s*293;
            boolean hot=hit(s<0?prev:next,x-24,563,48,64);
            var arrow=poly(x+s*16,595,x-s*13,574,x-s*13,616);
            line(g,alpha(INK,.83),7,arrow);
            fill(g,hot?BONE:grad(574,SUN,42,c(0xd58934)),arrow);
            line(g,GOLD,2,arrow);
        }
    }
    private void face(int i){
        int x=720+(i-1)*115;
        boolean selected=index==i;
        int id=raid==null?FACE+i:FIRST+3+i;
        boolean hot=hit(id,x-45,657,90,126);
        int y=selected||hot?658:669;
        Shape frame=cut(x-43,y,86,110,5);
        fill(g,alpha(INK,.68),cut(x-39,y+5,89,113,6));
        if(selected)glow(g,x,y+52,91,alpha(SUN,.85));
        var clip=g.getClip();g.clip(frame);
        g.drawImage(art.selectFaces[i],x-43,y,86,110,null);
        if(!selected&&!hot)fill(g,alpha(INK,.52),frame);
        g.setClip(clip);
        line(g,selected?SUN:hot?BONE:alpha(GOLD,.67),selected?4:2,frame);
        if(selected){
            gem(g,x,y-2,7,SUN);
            for(int s:new int[]{-1,1})gem(g,x+s*43,y+55,5,SUN);
        }
    }
    private void ribbon(boolean ok,int id){
        int x=ok?1309:0;
        boolean hot=hit(id,x,554,131,82);
        var p=(Graphics2D)g.create();
        if(ok){p.translate(1440,0);p.scale(-1,1);}
        Shape band=poly(-5,556,22,555,26,558,56,555,118,557,123,554,130,556,109,594,
                130,634,114,631,83,634,80,631,22,635,16,632,-5,633);
        p.translate(2,6);fill(p,alpha(INK,.55),band);p.translate(-2,-6);
        Color edge=id<0?c(0x818286):ok?c(0x5fc9df):c(0xee7549);
        fill(p,grad(555,hot?edge:id<0?c(0x595558):ok?c(0x28617a):c(0xb83125),80,ok?c(0x122430):c(0x5b1412)),band);
        line(p,hot?BONE:edge,2.6f,band);p.dispose();
        var back=new Path2D.Double();
        back.moveTo(22,590);back.lineTo(53,563);back.lineTo(53,580);
        back.quadTo(88,582,94,619);back.lineTo(81,619);back.quadTo(73,601,53,601);
        back.lineTo(53,617);back.closePath();
        Shape mark=ok?poly(1351,594,1362,583,1375,597,1406,566,1418,578,1375,621):back;
        line(g,INK,7,mark);fill(g,id<0?c(0x988e83):BONE,mark);
        if(hot||ok&&raid!=null)text(g,ok?(raid==null?"分配属性":"选初始牌"):"返回",ok?1369:65,666,UI,19,BONE);
    }

    private void camp(){
        if(raid.note.startsWith("撤离成功")||raid.note.startsWith("远征失败")){
            fill(g,alpha(INK,.82),cut(26,20,592,55,8));
            left(raid.note,44,47,UI,19,SUN);
        }
    }
}
