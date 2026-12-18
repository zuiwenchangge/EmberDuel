package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static java.lang.Math.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.BattleGlyph.*;

/** 独立于静态战斗缓存的血条和提示，动画期间沿用当前命中帧。 */
final class BattleHud {
    private static final Color DARK=c(0x171122),BLUE=c(0x89ebff),RED=c(0xff997b);
    private final Graphics2D g;
    private final RaidView v;
    private final RaidFight f,forecast;
    private final Raid r;
    private final GamePanel ui;
    private final boolean interactive;
    private final double pulse;
    BattleHud(Graphics2D g,RaidView v,RaidFight forecast){
        this.g=g;this.v=v;ui=v.ui;
        r=v.motion==null?v.r:v.motion.scene;
        f=v.motion==null?r.route.fight:v.motion.visible();
        this.forecast=forecast;
        interactive=v.motion==null&&!v.guide&&v.pending==null&&!ui.busy&&v.held<0;
        pulse=ui.reduced?.5:.5+.5*sin(ui.clock*.007);
    }
    private boolean over(int x,int y,int w,int h){
        return interactive&&abs(ui.pointerX-x)<w/2&&abs(ui.pointerY-y)<h/2;
    }
    private void note(int y,String symbol,String title,String body){
        var frame=cut(509,y,422,112,14);
        line(g,alpha(Color.BLACK,.36),7,frame);
        fill(g,grad(y,c(0x29253e),112,c(0x100f20)),frame);
        line(g,tone(symbol),1.5f,frame);
        draw(g,symbol,540,y+30,.78);
        RaidText.effect(g,title,729,y+27,338,34,21,true);
        rule(g,720,y+48,178);
        RaidText.effect(g,body,720,y+78,392,53,18,true);
    }
    void paint(){
        if(f.hp>0&&f.enemyHp>0)intent();
        String enemy=f.dummy?"试炼石像":f.rival==null?(r.route.hidden?City.BOSS[r.map]:Duel.foeName(f.foe)):
                r.route.zone.duelist.name()+" · "+r.route.zone.duelist.style();
        bar(false,HeroSelect.NAMES[r.job]+" · "+Raid.JOBS[r.job],f.hp,r.maxHp,f.shield);
        bar(true,enemy,f.enemyHp,f.enemyMax,f.enemyShield);
    }
    private void intent(){
        var a=v.motion!=null&&v.motion.slot<0&&v.motion.age<v.motion.lastImpact()?v.motion.before:f;
        String full=a.intent(),title=full.split(" · 承伤")[0];
        int damage=a.attack();
        boolean skip=full.startsWith("回合末")||full.startsWith("冻结");
        boolean pair=a.doubleStrike();
        String symbol;
        String number="";
        if(skip)symbol=full.startsWith("冻结")?"ice":"mark";
        else if(a.rival!=null){
            symbol=title.contains("撤离")?"flag":title.contains("剧毒")?"poison":title.contains("恢复")?"heal":
                    title.contains("防御")?"guard":title.contains("连击")?"double":damage>0?"sword":"star";
            number=title;
        }else if(damage==0){
            symbol=title.startsWith("防御")?"guard":"star";
            number=symbol.equals("guard")?a.foe==2?"+5":"+10":title.split("·")[0];
        }else{
            symbol=pair?"double":switch(a.foe){
                case 3,9,Duel.BOSS,Duel.DRAGON -> "fire";
                case Duel.QUEEN -> "frost";
                default -> "sword";
            };
            number=pair?damage%2==0?Combo.pair(damage):damage/2+" + "+(damage-damage/2):""+damage;
        }
        if(skip)number=title.split(" · ")[0];
        boolean hot=over(1105,139,134,102);
        double heavy=damage>=12&&!skip?pulse:0;
        int y=122-(int)(heavy*5);
        glow(g,1105,y,51,alpha(tone(symbol),hot?.68:.23+heavy*.25));
        draw(g,symbol,1105,y,(hot?1.52:1.27)+heavy*.12);
        if(pair&&damage%2==1)text(g,"×2",1143,y+7,UI,18,GOLD);
        if(!number.isEmpty())outlined(number,1105,165,number.length()>5?18:25,BONE);
        if(hot){
            String detail=a.rival!=null?Raid.JOBS[a.rival.job]+" · "+a.rival.energy+" 能量":
                    pair?"连续两击，分别为 "+damage/2+" 和 "+(damage-damage/2)+" 点":"";
            if(full.contains("撤离"))detail="对方将带走全部物资";
            else if(a.foe==5&&a.rival==null&&!skip)detail="按实际伤害的 30% 恢复生命";
            note(128,symbol,title,(detail.isEmpty()?"":detail+"。")+"现在结束回合，预计失去 "+a.projectedLoss()+" 点生命。");
        }
    }
    private void outlined(String s,int x,int y,int size,Color color){
        var font=font(UI,size);
        var vector=font.createGlyphVector(g.getFontRenderContext(),s);
        var box=vector.getVisualBounds();
        var shape=vector.getOutline((float)(x-box.getCenterX()),(float)(y-box.getCenterY()));
        line(g,DARK,4,shape);fill(g,color,shape);
    }
    private void bar(boolean enemy,String name,int hp,int maxHp,int shield){
        int x=enemy?CombatMotion.FOE:CombatMotion.HERO,y=Stage.RAID_FLOOR+46;
        int left=x-117;
        var change=v.motion==null?v.fading:v.motion.currentHit();
        int age=v.motion==null?v.fadeAge:v.motion.hitAge();
        int loss=change==null?0:enemy?change.enemy():change.hero();
        int remaining=hp,block=shield;
        boolean revive=false;
        if(forecast!=null){
            remaining=enemy?forecast.enemyHp:forecast.hp;
            block=enemy?forecast.enemyShield:forecast.shield;
            revive=enemy&&!f.revived()&&forecast.revived();
            if(revive)remaining=0;
        }
        String callout=revive?"触发复生":remaining==0&&hp>0?(enemy?"斩杀":"致命反震"):remaining!=hp?
                (remaining>hp?"+":"−")+abs(remaining-hp)+" 生命":"";
        if(shield!=block)callout+=(callout.isEmpty()?"":"  ")+(shield>block?"破盾 ":"护盾 +")+abs(shield-block);
        if(!callout.isEmpty())outlined(callout,x,y-25,20,remaining>hp?BLUE:GOLD);
        else text(g,name,x,y-26,UI,19,BONE);
        var bar=cut(left,y-7,234,14,7);
        line(g,DARK,7,bar);
        fill(g,c(0x3d1725),bar);
        Shape old=g.getClip();g.clip(bar);
        if(loss>0&&age<355){
            double t=clamp((age-78)/277.);
            rect(g,c(0xffc177),left,y-7,(int)(234*(hp+loss*(1-t*t))/maxHp),14);
        }
        int w=234*hp/maxHp,next=234*remaining/maxHp;
        rect(g,grad(y-7,c(0xff8265),12,c(0xbc1837)),left,y-7,w,14);
        if(shield>0){
            rect(g,grad(y-7,alpha(BLUE,.75),12,alpha(c(0x2169d4),.73)),left,y-7,w,11);
            rect(g,BLUE,left,y-7,234,2);
        }
        if(next!=w){
            rect(g,next<w?alpha(c(0xffe28b),.62+.36*pulse):c(0x5ce7b7),left+min(w,next),y-7,abs(next-w),14);
            rect(g,BONE,left+next,y-7,2,14);
        }
        g.setClip(old);
        Color rim=shield>0?BLUE:GOLD;
        line(g,rim,1.4f,bar);
        for(int side:new int[]{-1,1}){
            int edge=x+side*118;
            gem(g,edge,y,7,DARK);gem(g,edge,y,5,rim);gem(g,edge,y,2,DARK);
        }
        outlined(hp+" / "+maxHp,x,y,20,BONE);
        if(shield>0){
            int sx=x-139;
            draw(g,"guard",sx,y,1.04);
            outlined(""+shield,sx,y,18,BONE);
            if(over(sx,y,41,41))note(376,"guard","护盾 "+shield,"优先抵挡直接伤害，中毒和灼烧会穿过护盾。");
        }
        var list=f.effects(enemy);
        int step=min(37,310/max(1,list.size()));
        for(int i=0;i<list.size();i++){
            var effect=list.get(i);
            int sx=x+(2*i-list.size()+1)*step/2,sy=y+31;
            boolean hot=over(sx,sy,step+1,36);
            if(hot)glow(g,sx,sy,25,alpha(tone(effect.symbol()),.7));
            draw(g,effect.symbol(),sx,sy,min(.78,step/42.)*(hot?1.14:1));
            if(effect.count()>0)outlined(""+effect.count(),sx+10,sy+8,15,BONE);
            if(hot)note(376,effect.symbol(),effect.name(),effect.detail());
        }
    }
}

