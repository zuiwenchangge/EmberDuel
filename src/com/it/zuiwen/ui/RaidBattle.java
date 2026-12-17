package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 角色、意图和牌堆锚定在场景，手牌从底部展开。 */
final class RaidBattle {
    private static final Color NIGHT=c(0x101322), SUN=c(0xffd982), ICE=c(0x92ebed);
    private final Graphics2D g;
    private final RaidView v;
    private final RaidPaint p;
    private final Raid r;
    private final RaidFight f;
    private final Art art;
    private final int hover;
    private final RaidFight forecast;

    RaidBattle(Graphics2D g,RaidView v,Art art){
        this.g=g;this.v=v;this.art=art;
        p=v.paint;r=v.motion==null?v.r:v.motion.scene;
        f=v.motion==null?r.route.fight:v.motion.visible();
        hover=v.motion==null&&v.opening==null&&!v.guide&&v.pending==null&&!v.ui.busy?
                (v.held>=0?v.held:v.ui.focus-FIRST):-1;
        if(f.playable(hover)){
            forecast=f.simulation();forecast.play(hover);
        }else forecast=null;
    }
    void draw(){
        rect(g,grad(440,alpha(NIGHT,0),365,alpha(c(0x050a14),.94)),0,440,1440,370);
        BattleHeader.draw(g,v,r,f,art);
        fighters();
        if(v.aiming&&hover>=0&&hover<f.hand.size()){
            var from=CardDeal.slot(hover,f.hand.size());
            BattleScene.aim(g,from.x(),from.y()-18,v.ui.pointerX,v.ui.pointerY,v.aimed());
        }
        if(v.motion==null)new BattleHud(g,v,forecast).paint();
        BattleScene.energy(g,r.job,f.energy,v.ui.reduced?0:v.ui.clock);
        pile(DRAW_PILE,CardDeal.PILE_X,f.draw.size(),"抽牌堆",c(0x742540));
        pile(DISCARD_PILE,CardDiscard.PILE_X,f.discard.size(),"弃牌堆",c(0x255269));
        if(!f.exhaust.isEmpty())text(g,"已移出 "+f.exhaust.size(),1249,773,UI,17,BONE);
        BattleScene.end(g,v,f);
        hand();
        RelicIcon.raid(g,v,art,98,55);
    }
    private void fighters(){
        if(v.motion==null){
            art.attacks[r.job].raidIdle(g,335,v.ui.reduced?0:v.ui.clock);
            if(f.rival==null){
                var enemy=art.monsters[f.foe];
                enemy.draw(g,1105,Stage.RAID_FLOOR,enemy.raidSize(),0,false,false,false,false);
            }else{
                var flip=(Graphics2D)g.create();flip.translate(1440,0);flip.scale(-1,1);
                art.attacks[f.rival.job].raidIdle(flip,335,v.ui.reduced?0:v.ui.clock);flip.dispose();
            }
        }
        if(f.rival!=null){
            var panel=cut(497,264,446,140,14);
            fill(g,alpha(NIGHT,.88),panel);line(g,alpha(GOLD,.6),1.2f,panel);
            text(g,"对方上回合出牌",720,292,KAI,23,SUN);
            RaidText.effect(g,f.history.isEmpty()?"首次交锋，观察对方意图":f.history,720,336,410,55,18,true);
            text(g,"手牌 "+f.rival.hand.size()+"    抽牌堆 "+f.rival.draw.size()+"    弃牌堆 "+f.rival.discard.size(),720,381,UI,16,ICE);
        }
    }
    private void pile(int id,int x,int n,String label,Color color){
        boolean hot=p.hit(id,x-54,708,108,102);
        if(hot)glow(g,x,750,69,alpha(ICE,.58));
        var q=(Graphics2D)g.create();q.translate(x,750);
        for(int i=-1;i<=1;i++){
            q.rotate(i*.22,0,32);
            var b=cut(-21,-33,42,64,4);
            fill(q,color,b);line(q,NIGHT,5,b);line(q,GOLD,1.5f,b);
            q.rotate(-i*.22,0,32);
        }
        icon(q,"crest",0,0,.93,SUN);q.dispose();
        if(v.motion==null||v.motion.recycle()==null)badge(g,x,n);
        text(g,hot?"查看"+label:label,x,796,UI,16,hot?ICE:BONE);
    }
    static void badge(Graphics2D g,int x,int n){
        fill(g,NIGHT,new Ellipse2D.Double(x+6,747,38,38));
        text(g,""+n,x+25,765,NUM,21,SUN);
    }
    static void face(Graphics2D g,RaidPaint p,RaidFight f,int i,CardDeal.Slot s,boolean flying){
        var q=(Graphics2D)g.create();
        q.rotate(s.angle(),s.x(),s.y());
        boolean playable=f.playable(i);
        RaidCardFace.draw(q,p,f.hand.get(i),s.x(),s.y(),1.02,playable,false,flying?"抽入手牌":null,s.width());
        if(!playable)fill(q,alpha(NIGHT,.5),new RoundRectangle2D.Double(s.x()-101,s.y(),202,282,21,21));
        q.dispose();
    }
    private void hand(){
        int n=f.hand.size();
        CardDeal deal=v.motion==null?v.opening:v.motion.deal();
        // 抬起后仍使用原扇面的位置判定点击，避免相邻手牌反复争夺焦点。
        for(int i=0;i<n;i++){
            if(v.motion!=null&&f==v.motion.before&&(v.motion.slot<0||i==v.motion.slot))continue;
            if(deal!=null&&i>=deal.first)break;
            var slot=CardDeal.slot(i,n);
            int x=slot.x(),y=slot.y();
            if(i==hover){
                glow(g,x,y,125,alpha(SUN,.63));
                gem(g,x-78,y-15,10,SUN);
            }
            face(g,p,f,i,v.pose(slot,i),false);
            // 记录旋转后的实际轮廓，后绘制的卡牌优先响应。
            Shape hit=AffineTransform.getRotateInstance(slot.angle(),x,y).createTransformedShape(new Rectangle(x-104,y,208,286));
            v.ui.buttons.put(FIRST+i,new Rectangle(hit.getBounds().intersection(new Rectangle(0,0,1440,810))){
                @Override public boolean contains(int mx,int my){return hit.contains(mx,my);}
            });
        }
        if(v.opening!=null)v.opening.draw(g,p,f,v.openingAge);
        if(hover<0||hover>=n||deal!=null)return;
        if(v.aiming)return;
        boolean ok=f.playable(hover);
        int code=f.hand.get(hover);
        var panel=cut(466,135,508,119,16);
        fill(g,alpha(NIGHT,.94),panel);line(g,ok?ICE:c(0xff967f),1.6f,panel);
        RaidText.effect(g,RaidCards.desc(code),720,168,477,49,18,true);
        rule(g,720,195,178);
        RaidText.effect(g,ok?f.preview(hover,forecast):f.preview(hover),720,222,477,52,17,true);
        String hint=RaidCards.kind(code)==RaidCards.Kind.ATTACK?"点击或拖向敌人":"点击打出";
        RaidCardFace.draw(g,p,code,720,262,1.19,ok,false,ok?hint+" · "+((hover+1)%10):"暂不可用");
    }
}
