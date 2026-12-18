package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;

/** 统一按 200 × 280 绘制。费用在左上角，等级在插画与正文之间。 */
final class RaidCardFace {
    private static final Color EDGE=c(0x201621), PAPER=c(0xffefc8), INK=c(0x382327);
    private static final Color[] METAL={c(0xd4d5ca),c(0x81e6bd),c(0x7ed4ff),c(0xeba7ff),c(0xffda73)};
    private static final Color[] CLOTH={c(0x4d535d),c(0x116353),c(0x214d8c),c(0x6c3288),c(0x99401d)};

    static void draw(Graphics2D canvas,RaidPaint paint,int code,int x,int top,double scale,
                     boolean lit,boolean foil,String foot){
        draw(canvas,paint,code,x,top,scale,lit,foil,foot,200);
    }
    static void draw(Graphics2D canvas,RaidPaint paint,int code,int x,int top,double scale,
                     boolean lit,boolean foil,String foot,int visibleWidth){
        var g=(Graphics2D)canvas.create();
        g.translate(x,top);g.scale(scale,scale);g.translate(-100,0);
        boolean seal=code<0;
        int grade=seal?0:RaidCards.grade(code);
        Color metal=seal?GOLD:METAL[grade],cloth=seal?c(0x322644):CLOTH[grade];
        var frame=new RoundRectangle2D.Double(3,4,194,272,22,22);
        if(lit){
            Color aura=switch(RaidCards.kind(code)){
                case ATTACK -> c(0xffb080);
                case POWER -> c(0xd4a1ff);
                default -> c(0x7dffdf);
            };
            line(g,alpha(aura,.26),18,frame);
            line(g,aura,10,frame);
        }else line(g,alpha(Color.BLACK,.48),9,frame);
        fill(g,grad(0,metal,268,cloth),frame);
        line(g,EDGE,3,frame);
        line(g,foil?new GradientPaint(0,0,c(0x91fffb),90,92,c(0xfface8),true):metal,3,
                new RoundRectangle2D.Double(7,8,186,264,18,18));
        var page=cut(10,11,180,257,9);
        fill(g,seal?grad(10,cloth,260,c(0x11172d)):grad(139,PAPER,126,c(0xdfb782)),page);
        line(g,INK,2,page);
        if(seal){
            line(g,alpha(GOLD,.7),1.5f,cut(16,17,168,244,11));
            var ring=(Graphics2D)g.create();
            ring.translate(100,116);
            for(int i=0;i<12;i++){
                ring.rotate(Math.PI/6);
                line(ring,alpha(GOLD,.6),1.4f,poly(0,-76,18,-46,0,-13,-18,-46));
            }
            ring.dispose();
            glow(g,100,116,65,alpha(c(0xc19cff),.6));
            text(g,"？",100,115,KAI,56,GOLD);
            text(g,"封印牌",100,214,KAI,26,GOLD);
            text(g,"未鉴定",100,241,UI,15,BONE);
            g.dispose();return;
        }
        Shape old=g.getClip();
        var window=poly(10,22,190,22,190,126,171,142,100,154,29,142,10,126);
        g.clip(window);
        var transformSize=g.getTransform();
        double pixels=180*Math.hypot(transformSize.getScaleX(),transformSize.getShearY());
        var img=pixels<=250?paint.smallCard(code):paint.cardArt(code);
        // 标题带遮住插画上沿，按实际可见高度取景，给发饰和耳尖留出空间。
        double fit=Math.max(180./img.getWidth(),122./img.getHeight());
        int w=(int)Math.ceil(img.getWidth()*fit),h=(int)Math.ceil(img.getHeight()*fit);
        g.drawImage(img,100-w/2,93-h/2,w,h,null);
        if(foil)rect(g,new GradientPaint(47,0,alpha(Color.WHITE,0),105,40,alpha(c(0xcffaff),.32),true),8,17,184,134);
        g.setClip(old);
        line(g,EDGE,4,window);line(g,metal,2,window);
        // 拱形织带在插画上沿，尖角延伸到外框。
        var title=poly(2,15,34,7,100,3,166,7,198,15,191,44,151,39,100,37,49,39,9,44);
        fill(g,grad(4,cloth.brighter(),36,cloth.darker()),title);
        line(g,EDGE,4,title);line(g,metal,1.7f,title);
        String name=RaidCards.name(code);
        boolean tight=visibleWidth<145;
        int left=tight?32:43,span=Math.min(137,visibleWidth-left-6);
        int fs=22;
        while(fs>14&&g.getFontMetrics(font(UI,fs)).stringWidth(name)>span)fs--;
        var transform=g.getTransform();
        g.translate(left+span/2.,21);
        g.scale(Math.min(1.,(double)span/g.getFontMetrics(font(UI,fs)).stringWidth(name)),1);
        text(g,name,0,0,UI,fs,BONE);
        g.setTransform(transform);
        if(tight){g.translate(0,5);g.scale(.76,.76);}
        var coin=new Ellipse2D.Double(-4,0,44,44);
        fill(g,grad(0,GOLD,42,c(0x915131)),coin);line(g,EDGE,2.5f,coin);
        fill(g,grad(3,c(0x42578a),33,c(0x1b102b)),new Ellipse2D.Double(0,4,36,36));
        line(g,metal,1.6f,new Ellipse2D.Double(1,5,34,34));
        text(g,code%100==29?"×":""+RaidCards.cost(code),18,21,NUM,26,BONE);
        gem(g,18,1,4,GOLD);gem(g,18,43,4,GOLD);
        g.setTransform(transform);
        int job=RaidCards.job(code);
        if(!tight){
            String symbol=switch(RaidCards.kind(code)){
                case ATTACK -> "sword";case POWER -> "star";case SKILL -> "guard";case CURSE -> "mark";
            };
            BattleGlyph.draw(g,symbol,25,131,.55);
        }
        if(tight){
            g.translate(visibleWidth/2,145);
            g.scale(.68,.88);
            g.translate(-100,-145);
        }
        var tag=cut(48,132,104,26,7);
        fill(g,cloth,tag);line(g,EDGE,3,tag);line(g,metal,1.5f,tag);
        text(g,"DCBAS".charAt(grade)+" · "+(job<0?"通用":Raid.JOBS[job]),100,145,UI,16,BONE);
        for(int z:new int[]{20,180}){
            gem(g,z,251,6,cloth);gem(g,z,251,3,metal);
        }
        if(foot==null){g.dispose();return;}
        String[] lines=summary(code).split("\\n");
        int size=18;
        for(String line:lines)while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(line)>163)size--;
        int y=200-(lines.length-1)*(size+3)/2;
        for(String s:lines){
            print(g,s,100,y,size,INK);
            y+=size+3;
        }
        rect(g,alpha(INK,.36),31,239,138,1);
        print(g,(foil?"闪 · ":"")+foot,100,251,14,cloth.darker());
        g.dispose();
    }
    // 牌面按语义断行，完整的条件、上限和特殊规则在详情和悬停时展示。
    private static String summary(int code){
        int n=RaidCards.base(code);
        if(code%100>=33)return Forms.get(code%100).summary(n);
        String hit="造成"+n+"点伤害";
        return switch(code%100){
            case 2 -> hit+"\n施加2回合破甲";
            case 3 -> hit+"\n目标已破甲时\n抽1张牌";
            case 4 -> hit+"\n消耗破甲\n追加6点伤害";
            case 5 -> "每回合首次\n击中破甲目标时\n恢复1点能量";
            case 7 -> hit+"\n按护盾追加伤害\n最多追加15点";
            case 8 -> "本回合反弹\n护盾抵挡的伤害\n最多反弹18点";
            case 9 -> "回合结束时\n保留一半护盾\n最多保留12点";
            case 10 -> hit+"\n施加2层中毒";
            case 11 -> "中毒层数翻倍\n最多20层\n每回合限用一次";
            case 12 -> "消耗全部中毒\n每层造成4点伤害";
            case 13 -> "回合结束时\n中毒层数不再减少";
            case 14 -> hit+"\n施加2回合影印\n下次命中追加8点";
            case 15 -> hit+"\n每回合首次引爆\n影印时回1点能量";
            case 16 -> hit+"\n目标生命≤50%时\n改为"+(n+10)+"点伤害";
            case 17 -> "每回合首次\n引爆影印后\n重施2回合影印";
            case 18 -> hit+"\n点燃目标2回合\n每回合造成4点";
            case 19 -> hit+"\n目标燃烧时\n额外造成4点伤害";
            case 20 -> hit+"\n消耗燃烧，每剩\n1回合追加5点";
            case 21 -> "每回合首次\n点燃目标时\n立即造成4点伤害";
            case 22 -> hit+"\n施加2回合寒冷\n敌方直伤降低30%";
            case 23 -> "获得"+n+"点护盾\n消耗寒冷冻结敌人\n首领攻击降低60%";
            case 24 -> hit+"\n目标寒冷或冻结时\n改为"+(n+10)+"点伤害";
            case 25 -> "冻结敌人后\n下回合开始时\n获得8点护盾";
            case 26 -> "恢复6点生命\n本场战斗限用一次";
            case 27 -> hit+"\n恢复3点生命\n本场战斗限用一次";
            case 30 -> hit+"\n获得5点护盾";
            case 31 -> hit+"\n施加3层中毒";
            case 32 -> hit+"\n点燃目标2回合";
            case 29 -> "诅咒 · 无法打出\n可在商店移除";
            default -> RaidCards.desc(code);
        };
    }
    private static void print(Graphics2D g,String s,int x,int y,int size,Color color){
        g.setFont(font(UI,size));g.setColor(color);
        var fm=g.getFontMetrics();
        g.drawString(s,x-fm.stringWidth(s)/2,y+(fm.getAscent()-fm.getDescent())/2);
    }
}
