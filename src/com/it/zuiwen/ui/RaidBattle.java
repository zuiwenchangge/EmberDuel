package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 角色、意图和牌堆锚定在场景，手牌从底部展开。 */
final class RaidBattle {
    private static final Color NIGHT=c(0x101322), SUN=c(0xffd982), ICE=c(0x92ebed), CORAL=c(0xff967f);
    private final Graphics2D g;
    private final RaidView v;
    private final RaidPaint p;
    private final Raid r;
    private final RaidFight f;
    private final Art art;

    RaidBattle(Graphics2D g,RaidView v,Art art){
        this.g=g;this.v=v;this.art=art;
        p=v.paint;r=v.motion==null?v.r:v.motion.scene;
        f=v.motion==null?r.route.fight:v.motion.visible();
    }
    void draw(){
        rect(g,grad(440,alpha(NIGHT,0),365,alpha(c(0x050a14),.94)),0,440,1440,370);
        header();
        fighters();
        energy();
        pile(73,f.draw.size(),"抽牌堆",c(0x742540));
        pile(1367,f.discard.size(),"弃牌堆",c(0x255269));
        if(!f.exhaust.isEmpty())text(g,"已移出 "+f.exhaust.size(),1249,773,UI,17,BONE);
        endTurn();
        hand();
    }
    private void header(){
        rect(g,grad(0,c(0x1c3948),67,alpha(c(0x091621),.94)),0,0,1440,67);
        rect(g,alpha(GOLD,.64),0,66,1440,1);
        var face=cut(19,5,57,57,10);
        var clip=g.getClip();g.clip(face);
        p.cover(art.selectFaces[r.job],19,5,57,57);
        g.setClip(clip);line(g,GOLD,1.7f,face);
        icon(g,"heart",111,34,1.18,CORAL);
        text(g,f.hp+" / "+r.maxHp,188,32,UI,22,CORAL);
        g.drawImage(art.wares[7],265,13,44,44,null);
        text(g,""+r.gold,351,32,NUM,23,SUN);
        text(g,"威胁  "+r.route.threat,463,33,UI,19,BONE);
        text(g,f.rival==null?Raid.MAPS[r.map]+"   ·   第 "+r.route.floor+" 层":r.route.zone.name+"  ·  决斗",720,33,KAI,25,SUN);
        p.deckButton(955,33);
        p.button(BACK,"返回 [Esc]",1115,33,132,false);
        p.button(GUIDE,"手记 [H]",1249,33,112,false);
        p.button(ABANDON,"放弃",1370,33,94,false);
        fill(g,grad(66,c(0x372334),46,c(0x171627)),poly(595,66,845,66,815,100,720,116,625,100));
        line(g,alpha(GOLD,.75),1.5f,poly(595,66,845,66,815,100,720,116,625,100));
        text(g,"第 "+f.round+" 回合",720,87,KAI,23,SUN);
        rect(g,new GradientPaint(0,0,alpha(NIGHT,.8),542,0,alpha(NIGHT,0)),0,76,542,44);
        icon(g,"crest",40,98,1,SUN);
        text(g,r.talent(),74+g.getFontMetrics(font(UI,17)).stringWidth(r.talent())/2,97,UI,17,BONE);
    }
    private void fighters(){
        for(int x:new int[]{335,1105})glow(g,x,349,240,alpha(x==335?ICE:CORAL,.16));
        if(v.motion==null){
            art.attacks[r.job].idle(g,335,472,315);
            if(f.rival==null)art.monsters[f.foe].draw(g,1105,472,294,0,false,false,false,false);
            else{
                var flip=(Graphics2D)g.create();flip.translate(1440,0);flip.scale(-1,1);
                art.attacks[f.rival.job].idle(flip,335,472,305);flip.dispose();
            }
        }
        if(f.hp>0&&f.enemyHp>0)intent();
        health(335,HeroSelect.NAMES[r.job]+" · "+Raid.JOBS[r.job],f.hp,r.maxHp,f.shield,f.powers());
        if(f.rival!=null){
            var rival=r.route.zone.duelist;
            var panel=cut(497,264,446,140,14);
            fill(g,alpha(NIGHT,.88),panel);line(g,alpha(GOLD,.6),1.2f,panel);
            text(g,"对方上回合出牌",720,292,KAI,23,SUN);
            RaidText.effect(g,f.history.isEmpty()?"首次交锋，观察对方意图":f.history,720,336,410,55,18,true);
            text(g,"手牌 "+f.rival.hand.size()+"    抽牌堆 "+f.rival.draw.size()+"    弃牌堆 "+f.rival.discard.size(),720,381,UI,16,ICE);
            health(1105,rival.name()+" · "+rival.style(),f.enemyHp,f.enemyMax,f.enemyShield,
                (f.status().replaceFirst("^盾[0-9]+ *","")+" "+f.rival.powers()).trim());
        }else health(1105,r.route.hidden?City.BOSS[r.map]:Duel.foeName(f.foe),f.enemyHp,f.enemyMax,f.enemyShield,f.status().replaceFirst("^盾[0-9]+ *",""));
    }
    private void intent(){
        String intent=f.intent().split(" · ")[0];
        boolean attack=f.incoming()>0;
        int w=Math.max(161,g.getFontMetrics(font(UI,21)).stringWidth(intent)+79);
        var flag=cut(1105-w/2,87,w,48,15);
        fill(g,grad(87,attack?c(0x692d29):c(0x214657),48,NIGHT),flag);
        line(g,attack?CORAL:ICE,1.7f,flag);
        icon(g,intent.contains("防御")?"shield":"sword",1135-w/2,110,1.18,attack?CORAL:ICE);
        text(g,intent,1123,110,UI,21,BONE);
        if(f.rival==null)text(g,"预计受到 "+f.incoming()+" 点伤害",1105,153,UI,17,attack?CORAL:ICE);
        else text(g,intent.contains("撤离")?"本回合结束后带走全部物资":"意图预告  ·  "+Raid.JOBS[f.rival.job]+"  ·  "+f.rival.energy+" 能量",1105,153,UI,18,SUN);
    }
    private void health(int x,String who,int hp,int max,int shield,String state){
        text(g,who,x,492,UI,19,BONE);
        var bar=cut(x-120,509,240,19,9);
        fill(g,c(0x261521),bar);line(g,NIGHT,6,bar);
        var clip=g.getClip();g.clip(bar);
        rect(g,grad(509,c(0xff745a),19,c(0xad182d)),x-120,509,240*Math.max(0,hp)/max,19);
        rect(g,alpha(BONE,.24),x-120,510,240,3);
        g.setClip(clip);line(g,shield>0?ICE:GOLD,1.6f,bar);
        text(g,hp+" / "+max,x,517,UI,20,BONE);
        if(shield>0){
            icon(g,"shield",x-140,516,1.6,c(0x478aba));
            text(g,""+shield,x-140,516,UI,19,BONE);
        }
        if(!state.isEmpty()){
            rect(g,alpha(NIGHT,.72),x-211,535,422,47);
            RaidText.effect(g,state,x,558,409,46,17,true);
        }
    }
    private void energy(){
        int x=124,y=627;
        glow(g,x,y,94,alpha(c(0x7ae5ff),.38));
        for(int i=0;i<16;i++){
            var q=(Graphics2D)g.create();q.translate(x,y);q.rotate(i*Math.PI/8);
            fill(q,i%2==0?SUN:c(0xb87640),poly(-11,-46,0,i%2==0?-64:-55,11,-46,0,-33));q.dispose();
        }
        var orb=new Ellipse2D.Double(x-47,y-47,94,94);
        fill(g,new RadialGradientPaint(x-6,y-25,67,new float[]{0,1},new Color[]{c(0x417892),c(0x241139)}),orb);
        line(g,NIGHT,6,orb);line(g,GOLD,2,orb);
        text(g,""+f.energy,x-9,y-5,NUM,48,SUN);
        text(g,"/3",x+24,y+7,NUM,20,BONE);
        for(int i=-1;i<=1;i++)gem(g,x+i*18,y+32-3*i*i,6,i+1<f.energy?ICE:c(0x524054));
        text(g,"能量",x,y+76,UI,17,BONE);
    }
    private void pile(int x,int n,String label,Color color){
        var q=(Graphics2D)g.create();q.translate(x,750);
        for(int i=-1;i<=1;i++){
            q.rotate(i*.22,0,32);
            var b=cut(-21,-33,42,64,4);
            fill(q,color,b);line(q,NIGHT,5,b);line(q,GOLD,1.5f,b);
            q.rotate(-i*.22,0,32);
        }
        icon(q,"crest",0,0,.93,SUN);q.dispose();
        fill(g,NIGHT,new Ellipse2D.Double(x+6,747,38,38));
        text(g,""+n,x+25,765,NUM,21,SUN);
        text(g,label,x,796,UI,15,BONE);
    }
    private void endTurn(){
        boolean hot=p.hit(FIRST+f.hand.size(),1217,596,205,69);
        Shape flag=cut(1217,596,205,69,29);
        fill(g,grad(596,hot?c(0x964575):c(0x633257),69,c(0x251934)),flag);
        line(g,NIGHT,7,flag);line(g,hot?BONE:GOLD,2.4f,flag);
        line(g,alpha(GOLD,.51),1.2f,cut(1223,602,193,57,25));
        gem(g,1235,630,6,SUN);gem(g,1404,630,6,SUN);
        text(g,"结束回合",1319,629,UI,25,hot?SUN:BONE);
        text(g,"空格",1319,683,UI,16,BONE);
    }
    private void hand(){
        int n=f.hand.size(),hover=v.motion==null?v.ui.focus-FIRST:-1;
        double gap=Math.min(176,752./Math.max(1,n-1));
        // 抬起后仍使用原扇面的位置判定点击，避免相邻手牌反复争夺焦点。
        for(int i=0;i<n;i++){
            if(v.motion!=null&&f==v.motion.before&&i==v.motion.slot)continue;
            double offset=(i-(n-1)/2.)*gap,angle=offset*.00048;
            int x=720+(int)offset,y=609+(int)(offset*offset*.00018);
            var q=(Graphics2D)g.create();
            q.rotate(angle,x,y);
            boolean playable=f.playable(i);
            if(i==hover){
                glow(g,x,y,125,alpha(SUN,.63));
                gem(g,x-78,y-15,10,SUN);
            }
            RaidCardFace.draw(q,p,f.hand.get(i),x,y,1.02,playable,false,null,i==n-1?200:(int)(gap/1.02));
            if(!playable)fill(q,alpha(NIGHT,.5),new RoundRectangle2D.Double(x-101,y,202,282,21,21));
            q.dispose();
            // 记录旋转后的实际轮廓，后绘制的卡牌优先响应。
            Shape hit=AffineTransform.getRotateInstance(angle,x,y).createTransformedShape(new Rectangle(x-104,y,208,286));
            v.ui.buttons.put(FIRST+i,new Rectangle(hit.getBounds().intersection(new Rectangle(0,0,1440,810))){
                @Override public boolean contains(int mx,int my){return hit.contains(mx,my);}
            });
        }
        if(hover<0||hover>=n)return;
        boolean ok=f.playable(hover);
        int code=f.hand.get(hover);
        var panel=cut(466,135,508,119,16);
        fill(g,alpha(NIGHT,.94),panel);line(g,ok?ICE:CORAL,1.6f,panel);
        RaidText.effect(g,RaidCards.desc(code),720,168,477,49,18,true);
        rule(g,720,195,178);
        RaidText.effect(g,f.preview(hover),720,222,477,52,17,true);
        RaidCardFace.draw(g,p,code,720,262,1.19,ok,false,ok?"点击打出 · "+((hover+1)%10):"暂不可用");
    }
}
