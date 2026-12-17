package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import com.it.zuiwen.db.SaveStore.Slot;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.Loadout.*;

final class HeroView {
    static final int RESET_POINTS=133;
    private static final Color[] ACCENTS={c(0xdec4ff),c(0xffb586),c(0x95e4ff)};
    private static final Color[] INKS={c(0x171329),c(0x25151b),c(0x0c172d)};
    private static final Color JADE=c(0x8be6ce);
    private final GamePanel ui;
    private final Art art;
    int tab;

    HeroView(GamePanel ui){this.ui=ui;art=ui.arena.art;}
    void backdrop(Graphics2D g){
        SceneCache.draw(g,art.sky,0,0,1440,810);
        rect(g,grad(0,alpha(c(0x07151c),.87),810,alpha(c(0x07151c),.69)),0,0,1440,810);
        Skin.sparks(g,ui.reduced?0:ui.clock,0,1400);
    }
    private void portrait(Graphics2D g,int index,int x,int y,int width,int height,double hot){
        Shape border=cut(x,y,width,height,19);
        Shape clip=g.getClip();
        Color accent=ACCENTS[index];
        if(hot>0)glow(g,x+width/2,y+height/2,width/2+80,alpha(accent,hot*.65));
        g.clip(border);
        int innerWidth=width-14;
        BufferedImage image=art.portrait(index,innerWidth*g.getTransform().getScaleX());
        Color ink=INKS[index];
        fill(g,ink,border);
        Shape inner=cut(x+7,y+7,innerWidth,height-14,15);
        g.clip(inner);
        int imageHeight=innerWidth*image.getHeight()/image.getWidth();
        SceneCache.draw(g,image,x+7,y+7,innerWidth,imageHeight);
        int fade=Math.min(height-169,imageHeight)-129;
        rect(g,grad(y+fade,alpha(ink,0),129,ink),x,y+fade,width,height-fade);
        rect(g,grad(y+height-140,alpha(NIGHT,0),140,c(0x090e19)),x,y+height-140,width,140);
        g.setClip(clip);
        line(g,c(0x09090d),8,border);
        line(g,hot>.3?BONE:accent,(float)(1.5+hot*2),border);
        line(g,alpha(GOLD,.62),1,inner);
        for(int s:new int[]{-1,1}){
            int edge=x+width/2+s*(width/2-9);
            fill(g,GOLD,poly(edge,y+67,edge,y+21,edge-12*s,y+9,edge-60*s,y+9,edge-14*s,y+12,edge-3*s,y+23));
            gem(g,edge-s*9,y+18,5,GOLD);
        }
        gem(g,x+width/2,y+height-8,6,GOLD);
    }
    void saves(Graphics2D g){
        backdrop(g);
        Skin.heading(g,"旅途存档",84,1);
        Skin.ornament(g,720,137,215);
        text(g,ui.player+"     ·     经典爬塔",720,174,UI,21,Skin.SAND);
        for(Slot slot:Slot.values()){
            boolean auto=slot==Slot.AUTO;
            int y=213+(auto?0:201),id=auto?59:60;
            Color accent=auto?GOLD:JADE;
            Shape box=cut(218,y,1004,180,17);
            fill(g,grad(y,c(0x252432),180,c(0x0c141d)),box);
            line(g,alpha(accent,.48+.5*ui.hot(id)),1.6f,box);
            boolean show=!ui.busy&&!ui.readFailed;
            Tower t=show?ui.journal.preview(slot):null;
            boolean alive=t!=null&&t.duel.hero.isAlive();
            text(g,auto?"自动存档":"手动存档",481,y+37,KAI,29,accent);
            if(t!=null){
                Duel d=t.duel;
                int job=d.kit.job.ordinal();
                Shape clip=g.getClip();
                g.clip(cut(233,y+12,156,156,14));
                g.drawImage(art.thumbnails[job],233,y+12,156,156,null);
                rect(g,grad(y+86,alpha(NIGHT,0),83,NIGHT),233,y+86,156,83);
                g.setClip(clip);
                text(g,d.kit.job.title+(d.kit.style()==Style.BASE?"":" · "+d.kit.style().title),311,y+141,KAI,23,BONE);
                text(g,ui.journal.time(slot),739,y+38,UI,18,Skin.SAND);
                String progress=t.region().title+"  ·  "+t.floor()+" 层  ·  "+d.wins+" 胜";
                text(g,progress,551,y+86,UI,d.wins>999?16:21,BONE);
                text(g,SaveGame.stage(t),826,y+86,UI,18,accent);
                var h=d.hero;
                text(g,"生命 "+h.HP+" / "+h.maxHP+"       蓝量 "+h.mp+" / "+h.maxMP+"       "+d.kit.selected(1).title+"   ·   "+d.kit.selected(2).title,681,y+135,UI,18,Skin.SAND);
            }else{
                icon(g,auto?"crest":"gear",311,y+90,2.25,alpha(accent,.55));
                String reason=ui.busy?"正在同步…":ui.readFailed?"暂时无法读取":ui.journal.exists(slot)?"存档受损或版本不兼容":
                        auto?"确认出发后，每回合自动保存":"在游戏菜单中保存一个独立的进度";
                text(g,reason,669,y+102,UI,21,Skin.SAND);
            }
            ui.button(g,id,1087,y+90,202,alive?(auto?"1  继续旅途":"2  读取存档"):t!=null?"已结束":"不可用",auto&&alive,alive&&!ui.confirmSave);
        }
        String hint=ui.message.isEmpty()?(ui.journal.exists(Slot.MANUAL)?"读取手动档将更新自动档，手动档仍会保留":"自动档会在每个回合结束时更新"):ui.message;
        text(g,hint,720,637,UI,20,ui.message.isEmpty()?Skin.SAND:GOLD);
        ui.button(g,66,351,717,238,ui.confirmSave?"取消覆盖":"返回",false,!ui.busy);
        boolean canSave=ui.d!=null&&ui.d.hero.isAlive();
        if(canSave&&!ui.readFailed)ui.button(g,63,720,717,360,ui.confirmSave?"确认覆盖手动档":"S   保存至手动档",true,!ui.busy);
        else ui.button(g,62,720,717,310,"开始新旅途",false,!ui.busy&&!ui.readFailed);
        ui.button(g,61,1089,717,238,ui.readFailed?"重试读取":"刷新存档",false,!ui.busy&&!ui.confirmSave);
    }
    private void jobTitle(Graphics2D g,Job job,int x,int y){
        String name=switch(job){case WARRIOR->"GPT";case ROGUE->"Claude";case MAGE->"Gemini";};
        int titleWidth=g.getFontMetrics(font(BRUSH,54)).stringWidth(job.title);
        int nameWidth=g.getFontMetrics(font(NUM,29)).stringWidth(name);
        int mid=x+(titleWidth-nameWidth)/2;
        text(g,job.title,mid-20-titleWidth/2,y,BRUSH,54,BONE);
        gem(g,mid,y,4,GOLD);
        text(g,name,mid+20+nameWidth/2,y,NUM,29,ACCENTS[job.ordinal()]);
    }
    int previewStyle;
    void jobs(Graphics2D g){HeroSelect.draw(g,ui,null);}

    void travelPortrait(Graphics2D g,Job job){
        portrait(g,job.ordinal(),38,105,302,667,0);
        jobTitle(g,job,189,470);
        Skin.ornament(g,189,509,131);
    }

    void allocation(Graphics2D g,boolean hasSaves){
        backdrop(g);
        Skin.heading(g,"属性分配",57,1);
        int fontSize=20;
        while(fontSize>13&&g.getFontMetrics(font(UI,fontSize)).stringWidth(ui.player)>330)fontSize--;
        icon(g,"crest",111,57,.92,GOLD);
        int nameWidth=g.getFontMetrics(font(UI,fontSize)).stringWidth(ui.player);
        text(g,ui.player,143+nameWidth/2,57,UI,fontSize,Skin.SAND);

        Job job=ui.job;
        int index=job.ordinal();
        portrait(g,index,88,112,470,636,0);
        jobTitle(g,job,323,588);
        text(g,job.style,323,641,UI,21,ACCENTS[index]);
        Skin.ornament(g,323,673,179);
        gem(g,253,708,8,c(0x88dfff));
        text(g,"初始蓝量",319,708,UI,19,Skin.SAND);
        text(g,""+job.mp,390,706,NUM,25,BONE);

        Shape panel=cut(600,112,752,636,19);
        fill(g,grad(112,c(0x1b2230),636,c(0x090e19)),panel);
        line(g,alpha(Color.BLACK,.72),7,panel);
        line(g,grad(112,GOLD,636,DULL),1.6f,panel);
        line(g,alpha(GOLD,.33),1,cut(607,119,738,622,15));
        int remaining=ui.leftover();
        text(g,"剩余点数",694,173,KAI,26,BONE);
        text(g,""+remaining,787,169,NUM,40,remaining==0?JADE:GOLD);
        text(g,"/ 20",840,174,NUM,21,Skin.SAND);
        for(int i=0;i<20;i++){
            int x=888+i*14;
            gem(g,x,173,5,i<remaining?GOLD:c(0x4c4850));
        }
        Skin.ornament(g,976,219,341);
        text(g,"基础属性",735,250,UI,18,Skin.SAND);
        text(g,"分配点数",976,250,UI,18,Skin.SAND);
        text(g,"属性变化",1201,250,UI,18,Skin.SAND);
        statRow(g,0,322,"生命","heart",c(0xff8977),job.hp,10);
        statRow(g,1,432,"攻击","sword",GOLD,job.atk,2);
        statRow(g,2,542,"防御","shield",c(0x91d9f6),0,1);
        boolean ready=remaining==0;
        String hint=ready?(hasSaves?"确认出发将替换自动档，手动档保留":"点数已分配完毕，可以出发了"):"点击 + 分配点数，点击 − 收回点数";
        text(g,hint,976,622,UI,19,ready?(hasSaves?GOLD:JADE):Skin.SAND);
        ui.button(g,RESET_POINTS,1248,173,126,"重置",false,remaining<20);
        ui.button(g,5,807,686,250,"重选职业",false,true);
        ui.button(g,12,1126,686,302,"确认出发",true,ready);
        gem(g,976,740,6,GOLD);
    }

    private void statRow(Graphics2D g,int i,int y,String title,String symbol,Color color,int base,int step){
        int points=ui.points[i];
        Shape row=cut(641,y-45,670,90,12);
        fill(g,new GradientPaint(641,y,alpha(color,.16),1311,y,alpha(color,.04)),row);
        line(g,alpha(color,.26),1,row);
        icon(g,symbol,682,y-3,1.35,color);
        text(g,title,758,y-16,UI,24,BONE);
        text(g,"每点 +"+step,758,y+14,UI,17,Skin.SAND);
        ui.button(g,20+i*2,907,y-3,54,"−",false,points>0);
        text(g,""+points,976,y-5,NUM,29,BONE);
        ui.button(g,21+i*2,1045,y-3,54,"+",false,ui.leftover()>0);
        text(g,""+base,1141,y-4,NUM,23,Skin.SAND);
        fill(g,points>0?color:DULL,poly(1181,y-4,1199,y-4,1196,y-10,1209,y-3,
                1196,y+4,1199,y-2,1181,y-2));
        text(g,""+(base+points*step),1255,y-5,NUM,32,color);
        for(int j=0;j<20;j++)rect(g,j<points?color:alpha(color,.17),658+32*j,y+33,28,4);
    }

    void profile(Graphics2D g,boolean editable){
        backdrop(g);
        Duel d=ui.d;
        Job job=d.kit.job;
        portrait(g,job.ordinal(),78,94,357,596,0);
        text(g,job.title,257,499,BRUSH,55,BONE);
        text(g,"生命 "+d.hero.HP+" / "+d.hero.maxHP+"    蓝量 "+d.hero.mp+" / "+d.hero.maxMP,257,559,UI,18,BONE);
        text(g,"攻击  "+d.attack()+"       防御  "+d.defense(),257,607,UI,21,GOLD);
        text(g,"金币 "+d.gold+"    ·    强化  "+d.kit.level(d.kit.equipped(0))+" / "+d.kit.level(d.kit.equipped(1))+" / "+d.kit.level(d.kit.equipped(2)),257,655,UI,18,BONE);
        String[] tabs={tab==3?"远征装备":"装备","遗物","技能"};
        for(int i=0;i<3;i++)ui.button(g,46+i,639+277*i,121,237,(i==0&&tab==3?4:i+1)+"   "+tabs[i],tab==i||tab==3&&i==0,true);
        String hint=tab==1?"遗物自动生效，同种只获得一次":
                editable?tab!=2?"点击已获得的装备穿戴或卸下，每个部位可穿戴一件":d.kit.style()==Style.BASE?"常规流派可自由搭配两张技能牌":"当前为"+d.kit.style().title+"流派，点选下方技能将恢复常规流派":
                    "交战中仅可查看，返回地图后可以调整";
        text(g,hint,914,195,UI,19,Skin.SAND);
        if(tab==2)skills(g,d,editable);
        else items(g,d,editable);
        ui.button(g,5,256,747,256,editable?"返回旅途":"返回战斗",true,true);
        if(editable)ui.button(g,92,703,747,336,"觉醒 [V]  ·  "+d.kit.style().title+"流派",false,true);
        text(g,"按 C 或 Esc 返回",1140,747,UI,18,Skin.SAND);
    }

    private void tile(Graphics2D g,int x,int y,int id,boolean active,boolean select){
        double h=select?ui.hot(id):0;
        Shape p=cut(x,y,408,126,14);
        fill(g,grad(y,active?c(0x213b40):c(0x242532),126,c(0x101420)),p);
        if(h>0)fill(g,alpha(GOLD,h*.12),p);
        line(g,h>.2?BONE:active?JADE:alpha(DULL,.55),active?2:1,p);
        if(select)ui.buttons.put(id,new Rectangle(x,y,408,126));
    }
    private void items(Graphics2D g,Duel d,boolean editable){
        for(int i=0;i<6;i++){
            Item item=Item.values()[i+(tab==3?12:tab*6)];
            boolean owned=d.kit.owns(item),active=d.kit.active(item);
            int x=494+i%2*432,y=238+i/2*148;
            tile(g,x,y,49+i,active,owned&&editable&&tab!=1);
            g.drawImage(art.treasures[item.ordinal()],x+13,y+19,88,88,null);
            if(!owned)rect(g,alpha(NIGHT,.57),x+13,y+17,88,92);
            String slot=item.relic()?"遗物":item.quality()+SLOTS[item.slot()];
            text(g,d.kit.label(item),x+164,y+36,KAI,24,item.relic()?BONE:MarketView.quality(item));
            text(g,slot+" · "+(active?tab!=1?"已穿戴":"生效中":owned?"可穿戴":"未获得"),
                x+312,y+36,UI,16,active?JADE:owned?GOLD:DULL);
            text(g,item.effect,x+243,y+87,UI,17,owned?BONE:Skin.SAND);
        }
        if(tab==1)text(g,d.seal?"余辉印  ·  生效中    每次进食回复 5 蓝量":"第 2、5、8、10 层获得遗物，夜市另售余辉印",914,694,UI,18,GOLD);
        else{
            ui.button(g,79,632,694,262,tab==0?"远征装备  [4]":"基础装备  [4]",false,true);
            text(g,tab==0?"第 1、2、4、5、7、8 胜获得基础装备":"击败精英或在夜市购买，空位自动穿戴",1058,694,UI,18,GOLD);
        }
    }
    private void skills(Graphics2D g,Duel d,boolean editable){
        for(int i=0;i<4;i++){
            int x=494+i%2*432,y=276+i/2*198;
            Skill skill=d.kit.job.skill(i);
            boolean active=d.kit.selected(1+i/2)==skill,open=d.kit.unlocked(i);
            if(i%2==0)text(g,i==0?"2  ·  攻击技能":"3  ·  恢复技能",912,y-30,KAI,24,GOLD);
            tile(g,x,y,55+i,active,editable&&open&&!active);
            BufferedImage b=art.ability(skill);
            g.drawImage(b,x+16,y+13,118,58,null);
            text(g,skill.title,x+200,y+42,KAI,24,BONE);
            text(g,active?"已携带":open?"已解锁":unlockAt(i)+" 胜解锁",x+333,y+42,UI,17,active?JADE:GOLD);
            text(g,skill.description,x+204,y+95,UI,17,Skin.SAND);
        }
        text(g,"1  ·  "+d.kit.job.basic+"     普攻无消耗，始终携带",916,669,UI,20,BONE);
    }

    void loot(Graphics2D g,Duel d){
        var list=d.kit.finds();
        String unlocked=d.kit.newSkill();
        int count=list.size()+(unlocked.isEmpty()?0:1);
        if(count==0){
            glow(g,720,282,126,alpha(GOLD,.22));
            icon(g,"crown",720,282,2.45*ui.reveal()+.06,GOLD);
            return;
        }
        for(int i=0;i<count;i++){
            int x=720+(2*i-count+1)*(count>3?82:101);
            if(i<list.size()){
                Item item=list.get(i);
                g.drawImage(art.treasures[item.ordinal()],x-33,227,66,66,null);
                text(g,(item.relic()?"遗物":d.kit.active(item)?"穿戴":"获得")+" · "+item.title,x,311,UI,17,GOLD);
            }else{
                g.drawImage(art.ability(d.kit.job.skill(d.wins==2?1:3)),x-51,234,102,51,null);
                text(g,"解锁 · "+unlocked,x,311,UI,17,JADE);
            }
        }
    }
}
