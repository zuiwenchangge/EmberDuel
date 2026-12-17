package com.it.zuiwen.ui;

import com.it.zuiwen.domain.Charater;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;

/** 1440 × 810 的逻辑画布。舞台、战报和手牌共用同一个回合状态。 */
final class Arena {
    final Art art;
    final GamePanel ui;
    static final int LEFT=323, RIGHT=1117;
    private static final int CAST_START=110;
    static final Color[] TINT={c(0x83d6ff),c(0xff9860),c(0x7ee4b5)};
    Arena(GamePanel ui, Art art) {this.ui=ui; this.art=art;}

    private int priorHP, priorEnemyHP, priorMP, changedAt;
    void prepareAction() {
        priorHP=ui.d.hero.HP;
        priorEnemyHP=ui.d.enemy.HP;
        priorMP=ui.d.hero.mp;
        changedAt=265;
    }
    void beforeCounter() {
        prepareAction();
        changedAt=1035;
    }
    private double trail(int previous,int current) {
        if(!ui.acting || ui.reduced)return current;
        double t=clamp((ui.elapsed-changedAt-70)/340.);
        return current+Math.max(0,previous-current)*(1-t*t*(3-2*t));
    }
    private double dash(double t) {
        if(t<=0 || t>=680)return 0;
        if(t<100)return -.045*Math.sin(t*Math.PI/200);
        double p=clamp((t-100)/165);
        double back=clamp((t-325)/355);
        return 1.045*p*p*(3-2*p)-.045-back*back*(3-2*back);
    }

    void draw(Graphics2D g) {
        Duel d=ui.d;
        double time=ui.reduced?0:ui.clock;
        double intro=ui.intro ? clamp(ui.elapsed/1050.) : 1;
        double turn=ui.acting?ui.elapsed:-1000;
        boolean swing=turn<770;
        double t=swing ? turn : turn-770;
        boolean heal=swing && ui.card>=2;
        boolean block=!swing && d.threat()==0;
        var style=d.kit.style();
        boolean awake=style!=Loadout.Style.BASE;
        Color element=StyleView.tint(style);
        boolean frozen=d.effects.frozen()&&!d.boss();
        boolean strike=!heal&&!block;
        double hit=clamp((t-265)/460);
        boolean magic=swing&&strike&&d.kit.job==Loadout.Job.MAGE;
        boolean fireball=magic||!swing && !block && (d.foe==3||d.foe==9||d.boss()) && d.special;
        boolean heavy=swing?ui.card==1:d.boss()?d.heavy():d.special&&(d.foe==0||d.foe==8||d.foe==7);
        boolean combo=!swing&&d.special&&d.foe==1;
        int dir=swing?1:-1;
        int target=swing&&!heal||block&&(frozen||d.guarding()||d.boss()) ? RIGHT:LEFT;
        // 定格仅作用在渲染时间轴。伤害、回合与输入锁仍由 GamePanel.tick 决定。
        double hold=heavy?89:54;
        double motion=t<265||!strike?t:265+Math.max(0,t-265-hold)*415/(415-hold);
        double lunge=strike&&!fireball&&!ui.reduced?dash(motion):0;
        double pulse=strike?Math.pow(1-clamp((t-265)/262),2)*clamp((t-257)/16):0;
        double kick=strike?Math.sin(Math.PI*clamp((t-265)/258)):0;
        double push=ui.acting&&!ui.reduced?clamp((t-98)/164)*(1-clamp((t-365)/301)):0;
        Graphics2D world=(Graphics2D)g.create();
        double zoom=1+push*(strike?(heavy?.115:.071):.032)+.065*(1-intro);
        double cx=target-dir*(strike?215:0);
        world.translate(cx,342);world.scale(zoom,zoom);world.translate(-cx,-342);
        double shake=pulse*(heavy?12:7);
        world.translate(shake*Math.cos(t*.106),shake*.65*Math.sin(t*.084));
        var region=ui.tower==null?Chapter.BELL:ui.tower.region();
        Color aura=Chronicle.tint(region);
        Stage.draw(world,art,region,time,lunge*dir,push*(heavy?.37:.2));
        if(d.boss()){
            if(region==Chapter.BELL)rect(world,grad(0,alpha(c(0x430416),.61),445,alpha(c(0x7b1a03),.14)),0,0,1440,445);
            glow(world,RIGHT,301,230,alpha(region==Chapter.BELL?c(0xff4516):aura,(d.enraged()?.57:.28)+.09*Math.sin(time/190)));
        }
        int enter=(int)(360*Math.pow(1-clamp(intro*1.55),3));
        int run=(int)(lunge*(swing?586:d.boss()?0:d.elite()?600:new int[]{595,615,600,640,0}[d.foe]));
        int recoil=(int)((heavy?51:34)*kick);
        int hero=LEFT-enter+(swing?run:-recoil);
        int foe=RIGHT+enter+(swing?recoil:-run);
        int front=swing?hero:foe;
        if(lunge>.12) {
            for(int i=0;i<12;i++){
                int y=280+(i*73)%164;
                int end=front-dir*(94+i*7);
                fill(world,alpha(i%2==0?BONE:GOLD,.52*lunge),poly(end,y,end-dir*(70+19*i),y+5,end,y+6));
            }
        }
        if(strike&&!fireball) {
            Stage.dust(world,swing?LEFT:RIGHT,-dir,(t-110)/358,GOLD);
            Stage.dust(world,swing?LEFT:RIGHT,dir,(t-584)/180,DULL);
        }
        double fall=ui.acting ? clamp((t-355)/334):1;
        double arc=Math.sin(Math.PI*clamp(lunge))*(t<265?24:38);
        boolean impact=strike&&t>=265&&t<529;
        boolean windup=strike&&t>=0&&motion<172;
        boolean follow=t>=0&&(strike?motion>=172&&motion<468:t<560&&block);
        if(fireball)follow=t>=(magic?CAST_START:0)&&t<464;
        if(heal&&d.kit.job==Loadout.Job.MAGE)windup=t>=0&&t<464;
        if(frozen&&!swing)follow=false;
        int active=follow?2:windup?1:0, passive=impact?3:0;
        if(!d.hero.isAlive()||!d.enemy.isAlive())passive=3;
        int sprite=switch(d.kit.job){case WARRIOR->0;case ROGUE->6;case MAGE->7;};
        actor(world,sprite,hero,d.hero.isAlive()?0:fall,time,swing?arc:0,swing?active:passive,swing?0:pulse);
        actor(world,Duel.sprite(d.foe),foe,d.enemy.isAlive()?0:fall,time,swing?0:arc,swing?passive:active,swing?pulse:0);
        if(!d.enemy.isAlive()||!d.hero.isAlive())Stage.dissolve(world,d.enemy.isAlive()?LEFT:RIGHT,fall);
        if(awake&&d.enemy.isAlive()){
            if(d.effects.rounds()>0)trace(world,foe,style,time,element);
            if(frozen){
                double progress=clamp((turn-265)/375.)*(1-clamp((turn-1300)/200.));
                ice(world,foe,progress);
            }
        }
        if(ui.acting && !ui.reduced) {
            if(!strike){
                Color tone=awake&&(heal||frozen||d.effects.shield()>0)?element:heal?TINT[2]:d.boss()?TINT[1]:TINT[0];
                double power=Math.sin(Math.PI*clamp(t/680));
                glow(world,target,343,220,alpha(tone,.58*power));
                for(int j=0;j<3;j++){
                    double r=(58+32*j)*(.62+power*.38);
                    line(world,alpha(tone,.81*power),2,new Ellipse2D.Double(target-r,449-r*.19-j*6,r*2,r*.38));
                }
                if(block&&!frozen)icon(world,d.boss()?"crown":"shield",target-80,342,3.2*power+.01,alpha(tone,power));
            }
            if(heal || block) {
                double phase=clamp(t/700.);
                for(int i=0;i<16;i++){
                    double angle=phase*5+i*2.4;
                    int x=target+(int)(141*Math.cos(angle));
                    int y=463-(int)(phase*280)+i%4*13;
                    gem(world,x,y,5,alpha(heal?TINT[2]:d.boss()?TINT[1]:TINT[0],Math.sin(Math.PI*phase)));
                }
            }
            if(fireball&&!magic&&d.foe==Duel.QUEEN&&t<480){
                // 冰棱水平齐射，风暴则从斜上方落下。
                for(int i=-2;i<=2;i++){
                    double f=clamp((t-Math.abs(i)*18)/260.);
                    int ix=(int)(LEFT+115*i*.45+(heavy?320:650)*(1-f));
                    int iy=(int)(268+i*29-(heavy?406:95)*(1-f));
                    Graphics2D shard=(Graphics2D)world.create();
                    shard.translate(ix,iy);shard.rotate(heavy?-.93:-.12);
                    shard.setComposite(AlphaComposite.SrcOver.derive((float)clamp((410-t)/150.)));
                    glow(shard,0,0,64,alpha(aura,.73));
                    fill(shard,BONE,poly(-59,0,28,-11,50,0,28,11));
                    fill(shard,c(0x49c6ff),poly(-59,0,50,0,28,11));shard.dispose();
                }
            }else if(fireball&&!magic&&d.foe==Duel.DRAGON&&t<440){
                double reach=clamp(t/260.);
                int head=RIGHT-156,hitX=head-(int)((head-LEFT)*reach);
                double energy=clamp((440-t)/145.);
                for(int i=0;i<=28;i++){
                    double k=i/28.;
                    int px=(int)(head+(hitX-head)*k),py=(int)(249+52*k+Math.sin(k*10+t*.043)*16);
                    int radius=(int)((d.interrupted?27:heavy?67:43)*(1-.37*k));
                    glow(world,px,py,radius,alpha(c(0xb637ff),energy*.85));
                    glow(world,px,py,radius/2,alpha(BONE,energy*.9));
                }
            }else if(fireball && t<290 && (!magic||t>=CAST_START)) {
                for(int i=14;i>=0;i--){
                    double p=magic?clamp((t-CAST_START-3*i)/(265-CAST_START)):clamp((t-5*i)/270.);
                    int x=magic?(int)(LEFT+115+(RIGHT-LEFT-115)*p):(int)(RIGHT-132-(RIGHT-LEFT-132)*p);
                    int startY=magic?202:244;
                    int y=(int)(startY+(309-startY)*p-66*Math.sin(Math.PI*p));
                    if(!magic&&d.boss()&&heavy) {
                        int spread=(int)(116*Math.sin(p*Math.PI));
                        glow(world,x,y+spread,63-i*4,c(0xff4a10));
                        glow(world,x,y-spread,63-i*4,GOLD);
                    }
                    glow(world,x,y,72-i*4,magic?(awake?element:heavy?c(0x385cff):c(0x8456ff)):c(0xff4912));
                    glow(world,x,y,39-i*2,magic?(awake?BONE:heavy?c(0x6dfdff):c(0xff9fde)):GOLD);
                    if(i==0){
                        if(magic)fill(world,BONE,poly(x,y-29,x+7,y-7,x+29,y,x+7,y+7,
                                x,y+29,x-7,y+7,x-29,y,x-7,y-7));
                        else fill(world,BONE,new Ellipse2D.Double(x-17,y-17,34,34));
                    }
                }
            }
            if(t>=265&&hit<1) {
                Color tint=swing?TINT[Math.min(2,ui.card)]:c(0xff7843);
                if(magic)tint=c(0x67edff);
                else if(swing&&sprite==6)tint=c(0xd49cff);
                if(swing&&awake)tint=element;
                if(!swing&&d.boss())tint=aura;
                if(strike) {
                    burst(world,target,hit,tint,swing,heavy,fireball);
                    if(combo&&t>370)burst(world,target+23,clamp((t-370)/355),GOLD,true,false,false);
                }
                String number=heal?"+"+ui.result:block?d.zeroAction():"−"+ui.result;
                double pop=1+.30*Math.sin(Math.PI*clamp(hit*3.6));
                int y=205-(int)(Math.sqrt(hit)*107);
                Color col=heal?TINT[2]:block?TINT[0]:heavy?c(0xffcc72):BONE;
                // 数字从玩家肩侧升起，避开头像与发饰。
                int numberX=target==LEFT?LEFT+132:target;
                damageText(world,number,numberX,y,block?KAI:NUM,(int)((heavy?66:53)*pop),col,clamp((1-hit)*3));
                if(swing&&d.lastTick>0){
                    String dot=(style==Loadout.Style.TOXIN?"毒":"火")+" −"+d.lastTick;
                    damageText(world,dot,RIGHT-100,330-(int)(hit*73),KAI,33,element,clamp((1-hit)*3));
                }
                if(heal && ui.card==2)damageText(world,"−10",target-92,265-(int)(hit*95),NUM,35,TINT[1],clamp((1-hit)*2));
            }
        }
        world.dispose();
        double appear=clamp((intro-.66)/.34);
        Graphics2D controls=(Graphics2D)g.create();
        controls.setComposite(AlphaComposite.SrcOver.derive((float)appear));
        // 舞台保留到落脚线以下。卡牌优先注册，确保键盘从第一张可用牌开始。
        if(ui.screen==GamePanel.Screen.PLAY&&!ui.acting&&!ui.intro) {
            for(int i=0;i<3;i++)if(d.playable(i)) {
                int lift=ui.reduced?0:(int)(CARD_LIFT*ui.hot(i));
                ui.buttons.put(i,new Rectangle(cardX(i)-110,cardY(i)-12-lift,220,246+lift));
            }
        }
        hud(controls,d);
        if(appear>0) {
            health(controls,d.hero,LEFT_PANEL);
            health(controls,d.enemy,RIGHT_PANEL);
            if(!ui.acting && d.enemy.isAlive() && d.hero.isAlive()){
                intent(controls,d);
                if(awake&&ui.screen==GamePanel.Screen.PLAY)status(controls,d,element);
            }
        }
        controls.translate(0,(int)(220*Math.pow(1-appear,2)));
        history(controls,d);
        int top=ui.acting?ui.card:ui.focus;
        for(int i=0;i<3;i++)if(top!=i)card(controls,d,i);
        if(top>=0&&top<3)card(controls,d,top);
        controls.dispose();
        if(ui.intro) banner(g,intro,d);
    }

    // 效果贴住角色的落脚点，避免压住上方的意图和下方的血条。
    private void ice(Graphics2D g,int x,double progress){
        glow(g,x,357,195,alpha(c(0x49eafe),.58*progress));
        for(int i=-3;i<=3;i++){
            int left=x+i*35,foot=453-Math.abs(i)*5;
            int h=(int)((i%2==0?158:215)*progress);
            int top=foot-h,point=left+i*19;
            Shape shard=poly(left-14,foot,left-29,top+h/3,point,top,left+28,top+h/3,left+21,foot);
            fill(g,grad(top,alpha(c(0xdefeff),.95*progress),Math.max(1,h),alpha(c(0x2192d1),.36*progress)),shard);
            fill(g,alpha(c(0x127abe),.47*progress),poly(point,top,left+28,top+h/3,left+21,foot,left-7,foot));
            line(g,alpha(c(0xa8fbff),progress),2,shard);
            line(g,alpha(Color.WHITE,progress),2,new Line2D.Double(point,top,left-7,foot));
        }
    }
    private void trace(Graphics2D g,int x,Loadout.Style style,double time,Color tint){
        double cycle=time/530;
        for(int i=0;i<10;i++){
            double a=cycle+Math.PI*i/5;
            int px=x+(int)(136*Math.cos(a)),py=414+(int)(25*Math.sin(a));
            double age=(time/1150+i*.37)%1;
            if(style==Loadout.Style.TOXIN||style==Loadout.Style.BLAZE){
                py-=(int)(age*120);
                double opacity=Math.sin(Math.PI*age);
                glow(g,px,py,28,alpha(tint,.66*opacity));
                if(style==Loadout.Style.TOXIN){
                    int r=4+i%5;
                    line(g,alpha(tint,opacity),2,new Ellipse2D.Double(px-r,py-r,r*2,r*2));
                    gem(g,px-2,py-2,2,alpha(BONE,opacity));
                }else fill(g,alpha(tint,opacity),poly(px-6,py,px+4,py-29,px+7,py,px,py+6));
            }else{
                glow(g,px,py,21,alpha(tint,.52));
                gem(g,px,py,4,tint);
            }
        }
        if(style==Loadout.Style.SHADE||style==Loadout.Style.SUNDER){
            glow(g,x,308,72,alpha(tint,.52));
            for(int sign:new int[]{-1,1}){
                Shape slash=poly(x+sign*37,270,x+sign*7,311,x-sign*34,338,x-sign*5,304);
                fill(g,tint,slash);line(g,NIGHT,1.5f,slash);
            }
        }
    }
    private void actor(Graphics2D g,int index,int x,double fall,double time,double rise,int pose,double pulse) {
        if(fall>=1)return;
        if(pose==1&&art.windup[index]==null)pose=0;
        BufferedImage b=switch(pose){
            case 1 -> art.windup[index];
            case 2 -> art.attack[index];
            case 3 -> art.hurt[index];
            default -> art.bodies[index];
        };
        int height=index==13?342:index==14?(pose==2?300:342):index>=8?(index==10?270:306):HEIGHTS[pose][index];
        int w=(int)Math.round(height*(double)b.getWidth()/b.getHeight());
        Graphics2D a=(Graphics2D)g.create();
        a.translate(x,461);
        a.setComposite(AlphaComposite.SrcOver.derive((float)(1-fall)));
        for(int i=0;i<7;i++) {
            int r=Math.min(172,w/2+19)-i*7-(int)rise;
            a.setColor(new Color(5,3,6,index==7?20:45));a.fillOval(-r,-12+i,r*2,30-i*2);
        }
        a.translate(0,-rise);
        double sway=ui.reduced||pose!=0?0:.009*Math.sin(time/570+index*1.9);
        a.rotate((index==0||index==6||index==7?-1:1)*(fall*.64+.08*pulse)+sway);
        int y=index==4||index==5||index==13?(int)(Math.sin(time/470)*7)-15:0;
        if(index==7)y=-24+(ui.reduced?0:(int)(Math.sin(time/520)*5));
        a.drawImage(b,-w/2,-height+y,w,height,null);
        if(pose==3 && pulse>0){
            a.setComposite(AlphaComposite.SrcOver.derive((float)(.77*pulse)));
            a.drawImage(art.flash[index],-w/2,-height+y,w,height,null);
        }
        a.dispose();
    }
    private static final int ROGUE_HEIGHT=322, MAGE_HEIGHT=300;
    private static final int[][] HEIGHTS={
        {336,313,257,313,308,335,ROGUE_HEIGHT,MAGE_HEIGHT},
        {336,372,0,0,0,0,ROGUE_HEIGHT,MAGE_HEIGHT},
        {318,261,237,277,300,335,ROGUE_HEIGHT,MAGE_HEIGHT},
        {330,318,257,313,310,333,ROGUE_HEIGHT,MAGE_HEIGHT}
    };

    private void damageText(Graphics2D g,String s,int x,int y,String family,int size,Color col,double opacity) {
        Font f=font(family,size);
        Shape letters=f.createGlyphVector(g.getFontRenderContext(),s).getOutline();
        Rectangle2D bounds=letters.getBounds2D();
        Graphics2D a=(Graphics2D)g.create();
        a.translate(x-bounds.getCenterX(),y-bounds.getCenterY());
        line(a,alpha(NIGHT,opacity),7,letters);
        fill(a,alpha(col,opacity),letters);
        a.dispose();
    }

    private void burst(Graphics2D g,int x,double t,Color tint,boolean forward,boolean heavy,boolean fireball) {
        Graphics2D a=(Graphics2D)g.create();
        a.translate(x,330);a.scale(forward?1:-1,1);
        if(heavy)a.scale(1.18,1.18);
        glow(a,0,0,180,alpha(tint,.83*(1-t)));
        double radius=12+183*Math.sqrt(t);
        line(a,alpha(tint,.79*Math.pow(1-t,4)),(float)(1+9*(1-t)),new Ellipse2D.Double(-radius,-radius,2*radius,2*radius));
        for(int k=0;k<10;k++){
            a.rotate(Math.PI/5);
            int len=(int)((k%2==0?152:71)*(1-t)*(1-t));
            fill(a,alpha(BONE,1-t),poly(0,-10,len,0,0,10));
        }
        a.rotate(heavy?.76:-.78);
        for(int i=0;i<23;i++){
            a.rotate(2.4);
            int r=(int)((85+i*7)*Math.sqrt(t));
            fill(a,alpha(i%2==0?tint:BONE,1-t),poly(r,0,r+25,2,r+40,-2));
        }
        a.rotate(-2.4*23);
        if(t<.61&&!fireball) {
            double end=213*clamp(.4+t*5), start=-192+350*t*t;
            for(int i=0;i<2;i++) {
                Path2D sweep=new Path2D.Double();
                sweep.moveTo(start,52);
                sweep.quadTo(0,i==0?-80:-55,end,9);
                sweep.quadTo(0,i==0?6:-25,start,52);
                fill(a,alpha(i==0?tint:Color.WHITE,1-t),sweep);
            }
        }
        a.dispose();
    }

    // 交互区域与实际手牌共用坐标，悬停时保留原本的点击范围。
    private static final int LEFT_PANEL=202, RIGHT_PANEL=1440-LEFT_PANEL, CARD_LIFT=31;
    static int cardX(int index){return 720+(index-1)*222;}
    private static int cardY(int index){return index==1?531:544;}

    private void hud(Graphics2D g,Duel d) {
        Color ink=c(0x141321);
        rect(g,grad(0,alpha(ink,.96),90,alpha(ink,0)),0,0,1440,90);
        icon(g,"crest",44,36,1.05,GOLD);
        text(g,"余烬之境",137,36,BRUSH,34,BONE);
        rect(g,alpha(GOLD,.52),226,22,1,28);
        int battle=d.enemy.isAlive()||ui.acting?d.wins+1:d.wins;
        text(g,"第 "+battle+" 战",288,36,UI,19,BONE);
        icon(g,"crown",366,36,.86,GOLD);
        text(g,d.wins+" 胜",415,36,UI,19,GOLD);

        Shape round=poly(595,0,845,0,832,44,720,63,608,44);
        fill(g,grad(0,c(0x3a273a),60,ink),round);
        line(g,alpha(GOLD,.83),1.5f,round);
        for(int s:new int[]{-1,1}){
            gem(g,720+s*90,27,4,GOLD);
            int edge=720+s*122;
            rect(g,new GradientPaint(edge,28,GOLD,edge+s*96,28,alpha(GOLD,0)),
                    s<0?edge-96:edge,28,96,1);
        }
        text(g,"第 "+d.round+" 回合",720,26,KAI,27,BONE);
        if(!ui.sound.effects||ui.sound.unavailable)
            text(g,ui.sound.unavailable?"无音频设备":"音效关 [M]",515,46,UI,15,Skin.SAND);
        if(ui.screen!=GamePanel.Screen.WIN&&ui.screen!=GamePanel.Screen.LOSE){
            ui.nav(g,42,1020,36,"crest","角色 [C]");
            ui.nav(g,3,1200,36,"book","战斗说明");
            ui.nav(g,4,1357,36,"gear","菜单");
        }

        // 脚下留出地面和投影。左右信息区都从 494 开始，不跟随角色大小移动。
        rect(g,grad(463,alpha(ink,0),73,alpha(ink,.94)),0,463,1440,73);
        rect(g,grad(536,alpha(ink,.94),274,c(0x090c16)),0,536,1440,274);
        for(int x:new int[]{LEFT_PANEL,RIGHT_PANEL}){
            rect(g,new GradientPaint(x-163,494,alpha(GOLD,0),x,494,GOLD,true),x-163,494,326,1);
            gem(g,x,494,4,GOLD);
        }
        Skin.ornament(g,720,493,285);
    }

    private void health(Graphics2D g,Charater ch,int x) {
        int y=555;
        int nameSize=23;
        while(nameSize>12 && g.getFontMetrics(font(UI,nameSize)).stringWidth(ch.name)>140) nameSize--;
        String name=ch.name;
        while(g.getFontMetrics(font(UI,nameSize)).stringWidth(name)>140)name=name.substring(0,name.length()-2)+"…";
        text(g,name,x-67,y-33,UI,nameSize,BONE);
        icon(g,"sword",x+28,y-33,.78,GOLD);
        text(g,""+(ch==ui.d.hero?ui.d.attack():ch.attack),x+55,y-34,NUM,21,BONE);
        icon(g,"shield",x+95,y-33,.77,TINT[0]);
        text(g,""+(ch==ui.d.hero?ui.d.defense():ch.defense),x+121,y-34,NUM,21,BONE);
        Shape base=cut(x-139,y-12,278,25,7);
        line(g,c(0x110c10),7,base);fill(g,c(0x2e1b24),base);
        Shape old=g.getClip();
        g.clip(cut(x-136,y-9,272,19,5));
        int w=(int)(272L*ch.HP/ch.maxHP);
        int oldHP=ch==ui.d.hero?priorHP:priorEnemyHP;
        rect(g,c(0xffcd8a),x-136,y-10,(int)(272*trail(oldHP,ch.HP)/ch.maxHP),21);
        rect(g,grad(y-10,c(0xff6a51),19,c(0xb21f2d)),x-136,y-10,w,21);
        if(!ui.acting && ui.screen==GamePanel.Screen.PLAY && ui.focus>=0 && ui.focus<3 && ui.d.playable(ui.focus)) {
            int cost=ch==ui.d.enemy?ui.d.damage(ui.focus)+ui.d.tickPreview(ui.focus):ui.focus==0?0:10;
            int loss=Math.min(w,272*cost/ch.maxHP);
            int start=x-136+w-loss;
            if(loss>0){
                g.clipRect(start,y-10,loss,21);
                rect(g,c(0x7d2634),start,y-10,loss,21);
                int shift=ui.reduced?0:(int)((ui.clock/45)%11);
                for(int k=start-22+shift;k<start+loss+12;k+=11)
                    line(g,alpha(GOLD,.72),3,new Line2D.Double(k,y+10,k+11,y-10));
                rect(g,BONE,start,y-9,2,19);
            }
        }
        rect(g,alpha(BONE,.4),x-136,y-9,w,2);
        g.setClip(old);line(g,DULL,1.6f,base);
        icon(g,"heart",x-137,y,1.31,GOLD);
        gem(g,x+139,y,5,GOLD);
        text(g,ch.HP+" / "+ch.maxHP,x,y-1,NUM,19,Color.WHITE);
        if(ch==ui.d.hero) {
            var hero=ui.d.hero;
            int left=x-137,top=y+18;
            Shape bar=cut(left,top,274,19,6);
            line(g,NIGHT,5,bar);fill(g,c(0x102039),bar);
            g.clip(bar);
            rect(g,c(0x92e3ff),left,top,(int)(274*trail(priorMP,hero.mp)/hero.maxMP),19);
            rect(g,grad(top,c(0x35bcff),19,c(0x1756c4)),left,top,274*hero.mp/hero.maxMP,19);
            g.setClip(old);line(g,TINT[0],1.4f,bar);
            gem(g,left,top+9,10,TINT[0]);
            text(g,"MP   "+hero.mp+" / "+hero.maxMP,x,top+8,NUM,16,Color.WHITE);
        }
    }

    private void intent(Graphics2D g,Duel d) {
        int x=RIGHT_PANEL, y=602;
        boolean guard=d.guarding()||d.boss()&&d.round%3==1;
        boolean frozen=d.effects.frozen()&&!d.boss();
        String value=frozen?"跳过":guard?d.guarding()?"减伤":"0":
                d.special&&d.foe==1&&d.threat()%2==0?(d.threat()/2)+"×2":String.valueOf(d.threat());
        Color tint=guard||frozen?TINT[0]:TINT[1];
        Shape bar=cut(x-151,y-20,302,40,9);
        fill(g,alpha(tint,.09),bar);
        line(g,alpha(tint,.46),1,bar);
        icon(g,d.boss()?"crown":guard||frozen?"shield":"sword",x-126,y,.8,tint);
        text(g,"意图",x-88,y,UI,17,Skin.SAND);
        text(g,frozen?"冻结":d.intent(),x+9,y,UI,19,BONE);
        text(g,value,x+111,y,guard||frozen?UI:NUM,guard||frozen?17:21,tint);
        String note=d.boss()?d.bossNote():d.elite()?"精英 · "+(d.revived?"复生已消耗":Duel.rule(d.foe)):"";
        if(d.enemy.defending)note+=(note.isEmpty()?"":"   /   ")+"当前减伤 50%";
        if(!note.isEmpty()){
            int size=g.getFontMetrics(font(UI,16)).stringWidth(note)>306?14:16;
            text(g,note,x,643,UI,size,d.enemy.defending?TINT[0]:GOLD);
        }
    }

    private void status(Graphics2D g,Duel d,Color tint){
        int card=ui.focus;
        boolean aiming=card>=0&&card<3;
        String status=d.status();
        if(!status.isEmpty()){
            Shape banner=cut(503,175,434,44,11);
            fill(g,alpha(NIGHT,.92),banner);line(g,alpha(tint,.78),1.4f,banner);
            gem(g,524,197,5,tint);gem(g,916,197,5,tint);
            text(g,status,720,197,UI,19,tint);
        }
        if(aiming){
            Shape tip=cut(504,327,432,86,16);
            fill(g,alpha(NIGHT,.94),tip);line(g,alpha(tint,.85),1.5f,tip);
            String desc=card==0?d.kit.style().combo:d.kit.selected(card).description;
            text(g,desc,720,351,UI,17,BONE);
            text(g,d.preview(card),720,387,UI,19,tint);
        }
    }

    private void history(Graphics2D g,Duel d) {
        int start=Math.max(0,d.log.size()-4);
        icon(g,"book",55,631,.8,GOLD);
        text(g,"战斗记录",125,631,KAI,23,GOLD);
        rect(g,new GradientPaint(185,0,DULL,346,0,alpha(DULL,0)),185,632,161,1);
        for(int i=start;i<d.log.size();i++) {
            int y=666+31*(i-start);
            gem(g,49,y,3,DULL);
            String entry=d.log.get(i);
            int size=17;
            while(size>12 && g.getFontMetrics(font(UI,size)).stringWidth(entry)>292)size--;
            g.setFont(font(UI,size));g.setColor(i==d.log.size()-1?BONE:c(0xc1b3af));
            g.drawString(entry,62,y+6);
        }

        boolean responding=ui.acting && ui.elapsed>=770;
        String status=!d.hero.isAlive()?"战斗失败":!d.enemy.isAlive()?"战斗胜利":responding?"敌方回合":"你的回合";
        boolean aiming=ui.screen==GamePanel.Screen.PLAY && !ui.acting && ui.focus>=0 && ui.focus<3;
        String hint=responding&&d.effects.frozen()&&!d.boss()?"已冻结，跳过行动":aiming?(ui.focus==2?d.healingText():"预计伤害  "+d.damage(ui.focus)):
                ui.acting?(responding?d.intent():ui.card==3?"使用道具":d.hero.skillList.get(ui.card)):
                !d.hero.isAlive()||!d.enemy.isAlive()?"战斗结束":"你的回合   ·   选择行动";
        if(aiming&&ui.focus<2&&d.playable(ui.focus)&&d.tickPreview(ui.focus)>0)
            hint="合计伤害  "+(d.damage(ui.focus)+d.tickPreview(ui.focus));
        if(ui.acting)text(g,status,RIGHT_PANEL,606,KAI,25,GOLD);
        text(g,hint,RIGHT_PANEL,685,UI,20,aiming?TINT[ui.focus]:BONE);
        ui.button(g,27,RIGHT_PANEL,746,266,"      背包   × "+d.hero.packageList.size(),false,!ui.acting&&!ui.intro);
        int rise=ui.reduced?0:(int)(5*ui.hot(27));
        g.drawImage(art.items[5],RIGHT_PANEL-85,714-rise,60,60,null);
        text(g,"4",RIGHT_PANEL-108,746,NUM,20,GOLD);
    }

    private void card(Graphics2D base,Duel d,int i) {
        Graphics2D g=(Graphics2D)base.create();
        boolean enabled=d.playable(i), hot=ui.focus==i&&!ui.acting;
        Color tint=i==1&&d.kit.style()!=Loadout.Style.BASE?StyleView.tint(d.kit.style()):TINT[i];
        int x=cardX(i), y=cardY(i);
        double lift=ui.hot(i);
        boolean playing=ui.acting&&ui.card==i&&!ui.reduced;
        if(!ui.reduced)y-=(int)(lift*CARD_LIFT);
        if(ui.intro)y+=(int)(130*Math.pow(1-clamp((ui.elapsed-708-i*46)/250.),3));
        if(playing){
            double p=clamp(ui.elapsed/262.);
            double back=clamp((ui.elapsed-401)/240.);
            Shape slot=cut(x-98,y,196,220,14);
            fill(g,alpha(NIGHT,.59*(1-back)),slot);
            line(g,alpha(tint,.45*(1-back)),2,slot);
            glow(g,x,y+110,80,alpha(tint,.29*(1-back)));
            icon(g,i==2?"heart":"sword",x,y+110,2.05,alpha(tint,.67*(1-back)));
            if(p<1){
                double speed=p*p, dir=i==2?-1:1;
                int tx=i==2?LEFT:RIGHT;
                int px=x+(int)((tx-x)*speed),py=y+110-(int)((y-211)*speed+122*Math.sin(p*Math.PI));
                fill(g,new GradientPaint(x,y+110,alpha(tint,0),px,py,alpha(tint,.58)),
                     poly(x-50,y+104,px,py,x+50,y+104));
                g.setComposite(AlphaComposite.SrcOver.derive((float)clamp((1-p)*2.7)));
                x=px;y=py-110;
                g.translate(px,py);g.rotate(dir*.64*speed);
                double scale=1-.89*speed;
                g.scale(scale,scale);g.translate(-px,-py);
            } else {
                y+=(int)(129*(1-back)*(1-back));
                g.setComposite(AlphaComposite.SrcOver.derive((float)back));
            }
        }
        g.translate(x,y+110);
        double magnify=ui.reduced?1:1+.045*lift;
        g.scale(magnify,magnify);
        g.rotate((1-lift)*(i-1)*.05+(ui.reduced?0:ui.cardAngle*lift));
        g.translate(0,-110);
        Shape outer=cut(-102,0,204,222,12),inner=cut(-98,4,196,214,10);
        if(lift>.01)glow(g,0,109,152,alpha(tint,.50*lift));
        line(g,alpha(Color.BLACK,.72),6,outer);
        fill(g,grad(0,c(0xffe3ac),220,c(0xa57553)),outer);
        line(g,hot?BONE:GOLD,hot?3:1.5f,outer);
        fill(g,grad(130,c(0x412637),89,c(0x20182c)),inner);
        Shape clip=g.getClip();
        g.clip(inner);
        BufferedImage image=art.hand(d.kit,i);
        // 等比铺满画窗，图集中的宽图居中取景。
        double scale=Math.max(196./image.getWidth(),115./image.getHeight());
        int width=(int)Math.ceil(image.getWidth()*scale),height=(int)Math.ceil(image.getHeight()*scale);
        g.clipRect(-98,32,196,115);
        g.drawImage(image,-width/2,32+(115-height)/2,width,height,null);
        g.setClip(clip);
        g.clip(inner);
        Shape ribbon=poly(-100,0,100,0,100,32,0,38,-100,32);
        fill(g,grad(3,hot?Color.WHITE:c(0xe6fbf5),36,c(0x8fcac9)),ribbon);
        line(g,GOLD,1.6f,ribbon);
        Shape footer=poly(-100,137,0,146,100,137,100,222,-100,222);
        fill(g,grad(137,c(0x382435),85,c(0x20182c)),footer);
        line(g,GOLD,1.5f,footer);
        g.setClip(clip);
        line(g,alpha(GOLD,.70),1,inner);
        gem(g,0,146,5,BONE);
        String title=d.hero.skillList.get(i);
        int size=25;
        while(size>15&&g.getFontMetrics(font(UI,size)).stringWidth(title)>150)size--;
        g.setFont(font(UI,size));
        FontMetrics fm=g.getFontMetrics();
        g.setColor(c(0x311d39));
        g.drawString(title,8-fm.stringWidth(title)/2,19+(fm.getAscent()-fm.getDescent())/2);
        text(g,i==2?d.healingText():"造成 "+d.damage(i)+" 点伤害",0,166,UI,19,i==2?TINT[2]:BONE);
        int refund=d.refund(i);
        if(enabled&&i>0){
            int shift=refund>0?-31:0;
            icon(g,"heart",-39+shift,196,.74,TINT[1]);
            text(g,"10",-15+shift,195,NUM,18,BONE);
            gem(g,16+shift,196,9,TINT[0]);
            text(g,"10",40+shift,195,NUM,18,BONE);
            if(refund>0)text(g,"回蓝 "+refund,57,195,UI,15,TINT[0]);
        }
        Shape key=new Ellipse2D.Double(-109,-5,42,42);
        line(g,NIGHT,4,key);fill(g,grad(-5,c(0x59374f),42,c(0x23172a)),key);line(g,GOLD,2,key);
        text(g,String.valueOf(i+1),-88,15,NUM,23,BONE);
        gem(g,0,221,5,GOLD);
        if(!ui.reduced && lift>.01){
            int beam=(int)((ui.clock%1750)/1750.*485)-192;
            g.clip(outer);
            fill(g,new GradientPaint(beam,0,alpha(BONE,0),beam+45,17,alpha(BONE,.21*lift),true),
                    poly(beam,0,beam+100,0,beam+15,222,beam-85,222));
            g.setClip(clip);
            line(g,new GradientPaint(-97,0,alpha(tint,.13*lift),beam+80,222,alpha(BONE,.96*lift),true),3,outer);
        }
        if(!enabled)fill(g,alpha(NIGHT,.48),outer);
        if(i==0||!enabled)
            text(g,i==0?"无消耗":d.hero.mp<10?"蓝量不足":"生命不足",0,195,UI,17,i==0?BONE:c(0xffb8a3));
        g.dispose();
    }

    private void banner(Graphics2D g,double progress,Duel d) {
        double a=clamp((1-progress)*4);
        Graphics2D b=(Graphics2D)g.create();
        b.setComposite(AlphaComposite.SrcOver.derive((float)a));
        int height=(int)(65*a);
        rect(b,NIGHT,0,0,1440,height);rect(b,NIGHT,0,810-height,1440,height);
        int w=(int)(422*(1-Math.pow(1-clamp(progress*4),3)));
        b.clipRect(720-w,261,w*2,155);
        fill(b,alpha(NIGHT,.92),poly(298,290,1111,269,1087,301,1142,302,1098,369,325,390,357,359,290,361));
        rule(b,720,290,334);
        text(b,d.boss()?"章节首领   ·   "+d.enemy.name:"第 "+(d.wins+1)+" 战   ·   "+d.enemy.name,720,330,BRUSH,54,d.boss()?GOLD:BONE);
        rule(b,720,373,334);
        b.dispose();
    }
}
