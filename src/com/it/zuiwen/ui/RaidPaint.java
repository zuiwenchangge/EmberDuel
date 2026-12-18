package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 与经典界面共用 1440×810 坐标、字体、图集和按钮命中表。 */
final class RaidPaint {
    private static final Color INK=c(0x0a111e),JADE=c(0x89e5ce),RED=c(0xff9983),BLUE=c(0x98ceff),MUTED=c(0xc4c9cb);
    private static final Color[] RANK={BONE,JADE,BLUE,c(0xe3adff),GOLD};
    private final RaidView v;
    private final GamePanel ui;
    private final Art art;
    private Graphics2D g;
    private Raid r;

    private final RaidScroll scroll;
    RaidPaint(RaidView view,Art art){this.v=view;ui=v.ui;this.art=art;scroll=new RaidScroll(v,art);}
    private void label(String s,int x,int y,int w,int size,Color color){
        if(s==null||s.isEmpty())return;
        while(size>15&&g.getFontMetrics(font(UI,size)).stringWidth(s)>w)size--;
        var fm=g.getFontMetrics(font(UI,size));
        if(fm.stringWidth(s)>w){
            int i=s.length();
            while(i>0&&fm.stringWidth(s.substring(0,i)+"…")>w)i--;
            s=s.substring(0,i)+"…";
        }
        text(g,s,x,y,UI,size,color);
    }
    private void lines(String s,int x,int y,int w,int size,int max,Color color){
        if(s==null)return;
        var fm=g.getFontMetrics(font(UI,size));
        for(int line=0;line<max&&!s.isEmpty();line++){
            int n=1;
            if(line<max-1)while(n<s.length()&&fm.stringWidth(s.substring(0,n+1))<=w)n++;
            else n=s.length();
            label(s.substring(0,n),x,y+line*(size+5),w,size,color);
            s=s.substring(n);
        }
    }
    private void box(int x,int y,int w,int h,Color rim,boolean hot){
        var border=cut(x,y,w,h,10);
        fill(g,grad(y,hot?c(0x473726):alpha(c(0x192533),.96),h,alpha(INK,.97)),border);
        line(g,alpha(rim,hot?.99:.47),hot?2:1.2f,border);
        if(hot)rect(g,rim,x+14,y,w-28,2);
    }
    boolean hit(int id,int x,int y,int w,int h){
        if(id<0)return false;
        ui.buttons.put(id,new Rectangle(x,y,w,h));return ui.focus==id;
    }
    void button(int id,String name,int x,int y,int w,boolean main){
        boolean hot=hit(id,x-w/2,y-24,w,48);
        if(id<0){
            Shape b=cut(x-w/2,y-24,w,48,9);
            fill(g,alpha(INK,.6),b);line(g,alpha(MUTED,.24),1,b);
            label(name,x,y,w-12,20,alpha(MUTED,.61));return;
        }
        if(main){
            fill(g,grad(y-23,hot?BONE:GOLD,46,c(0xb27d41)),cut(x-w/2,y-24,w,48,9));
            line(g,GOLD,1,cut(x-w/2+4,y-20,w-8,40,7));
            g.setFont(font(UI,20));g.setColor(INK);
            var fm=g.getFontMetrics();
            g.drawString(name,x-fm.stringWidth(name)/2,y+(fm.getAscent()-fm.getDescent())/2);
        }else{
            box(x-w/2,y-24,w,48,GOLD,hot);
            label(name,x,y,w-12,20,hot?GOLD:BONE);
        }
    }
    void cover(BufferedImage im,int x,int y,int w,int h){
        Shape clip=g.getClip();g.clipRect(x,y,w,h);
        double scale=Math.max((double)w/im.getWidth(),(double)h/im.getHeight());
        int nw=(int)Math.ceil(im.getWidth()*scale),nh=(int)Math.ceil(im.getHeight()*scale);
        g.drawImage(im,x+(w-nw)/2,y+(h-nh)/2,nw,nh,null);g.setClip(clip);
    }
    void sprite(BufferedImage im,int x,int base,int w,int h){
        double ratio=Math.min((double)w/im.getWidth(),(double)h/im.getHeight());
        int sw=(int)(im.getWidth()*ratio),sh=(int)(im.getHeight()*ratio);
        g.drawImage(im,x-sw/2,base-sh,sw,sh,null);
    }
    void draw(Graphics2D canvas){
        if(v.motion!=null){
            animate(canvas,v.motion);
            return;
        }
        g=canvas;r=v.r;
        if(v.practice!=null&&!r.active)new PracticePaint(g,v,art).draw();
        else if(v.cityOpen&&r!=null)v.city.draw(g,art);
        else if(v.deckOpen)RaidDeck.draw(g,v,art);
        else if(v.selecting())HeroSelect.draw(g,ui,v);
        else if(r!=null&&(v.homeVault||!r.active||v.spoils()))new RaidLobby(g,v,art).draw();
        else drawScene();
        if(v.practice!=null&&v.practice.ended(r))new PracticePaint(g,v,art).report();
        if(v.guide)guide();
        if(v.pending!=null)confirm();
        if(!v.error.isEmpty()){
            rect(g,INK,0,725,1440,85);
            label(v.error,617,767,1110,21,RED);
            button(RELOAD,"重新载入",1290,766,210,true);
        }
        if(ui.busy){
            ui.buttons.clear();
            label(r==null?"正在读取远征记录…":"保存中",r==null?720:97,r==null?407:767,360,20,GOLD);
        }
        g=null;r=null;
    }
    // 动作开始和命中时各绘制一次静态层。中间帧只绘制角色、特效与飘字。
    private void animate(Graphics2D canvas,CombatMotion motion){
        double scale=Math.min(2,canvas.getTransform().getScaleX());
        int w=Math.max(1,(int)Math.round(1440*scale)),h=Math.max(1,(int)Math.round(810*scale));
        if(motion.backdrop==null||motion.backdrop.getWidth()!=w||motion.backdrop.getHeight()!=h){
            motion.backdrop=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            motion.painted=null;
        }
        if(motion.painted!=motion.visible()){
            g=motion.backdrop.createGraphics();
            g.scale(w/1440.,h/810.);
            g.setRenderingHints(canvas.getRenderingHints());
            r=motion.scene;
            if(v.practice!=null)SceneCache.draw(g,art.dojo,0,0,1440,810);
            else Stage.backdrop(g,art,r.map,true);
            new RaidBattle(g,v,art).draw();
            g.dispose();g=null;r=null;
            motion.painted=motion.visible();
            ui.buttons.clear();
        }
        canvas.drawImage(motion.backdrop,0,0,1440,810,null);
        BattleScene.air(canvas,motion.scene.map,ui);
        motion.draw(canvas,art);
        new BattleHud(canvas,v,null).paint();
        motion.drawCards(canvas,this);
    }
    private void drawScene(){
        boolean battle=v.battle();
        if(!battle&&v.salvage.room()&&r.route.zone==null){
            SceneCache.draw(g,art.searchRoom,0,0,1440,810);
            BattleHeader.search(g,v,r,art);
            new TreasureRoom(g,v,art).draw();
            RelicIcon.raid(g,v,art,89,38);
            return;
        }
        if(battle){
            if(v.practice!=null)SceneCache.draw(g,art.dojo,0,0,1440,810);
            else Stage.backdrop(g,art,r.map,true);
            BattleScene.air(g,r.map,ui);
        }
        else{
            SceneCache.draw(g,r==null?art.sky:art.maps[r.map],0,0,1440,810);
            rect(g,grad(0,alpha(INK,.84),810,alpha(INK,.68)),0,0,1440,810);
            if(!ui.reduced)Skin.sparks(g,ui.clock,0,1430);
        }
        if(v.onMap())scroll.draw(g);
        else if(battle){
            new RaidBattle(g,v,art).draw();
            if(v.fading!=null&&ui.focus<FIRST)v.fading.draw(g,v.fadeAge,v.fadeLane);
        }
        else{
            rect(g,alpha(INK,.9),0,0,1440,77);
            rect(g,alpha(GOLD,.48),0,76,1440,1);
            button(BACK,v.inventory?"返回探索":"返回 [Esc]",102,38,156,false);
            if(r!=null){
                header();
                if(v.salvage.room()){
                    v.salvage.drawSearch(g);
                    RelicIcon.raid(g,v,art,105,44);
                }else if(!v.inventory&&r.route.zone!=null){
                    new ZonePaint(g,v,art).draw();
                    RelicIcon.raid(g,v,art,98,36);
                }
                else{
                    tabs();
                    if(v.salvage.grid())v.salvage.drawGrid(g);
                    else if(v.inventory&&(v.group.equals("遗物")||v.group.equals("探索牌")))KitPaint.draw(g,v,art);
                    else list();
                }
                footer();
            }
        }
    }
    void deckButton(int x,int y){
        boolean hot=hit(DECK,x-60,y-22,120,44);
        Color ink=hot?GOLD:c(0x92ebed);
        var border=cut(x-60,y-22,120,44,9);
        fill(g,hot?c(0x493725):alpha(INK,.48),border);
        line(g,alpha(ink,hot?1:.52),1.3f,border);
        icon(g,"book",x-36,y,.88,ink);
        text(g,"牌组 "+r.deck.size(),x+15,y,UI,18,ink);
    }
    void header(){
        String title=r.active?Raid.MAPS[r.map]+"  ·  "+(r.route.floor==0?"入口":r.route.floor+" 层"):"远征营地";
        text(g,title,343,38,KAI,r.active?28:35,GOLD);
        if(r.active){
            int hp=v.battle()?r.route.fight.hp:r.hp;
            icon(g,"heart",514,38,.92,GOLD);
            label(hp+" / "+r.maxHp,587,38,109,21,hp*3<=r.maxHp?RED:BONE);
            label("金币 "+r.gold,758,23,218,18,GOLD);
            label("威胁 "+r.route.threat+"  ·  "+r.route.danger(),758,52,218,17,r.route.threat>=20?RED:BONE);
            deckButton(944,38);
            if(r.route.inventoryAllowed())button(BAG,v.inventory?"继续探索 [I]":"行囊 [I]",1090,38,146,false);
        }else label("金库  "+r.bank+"      藏品  "+r.vault.size()+"      成功撤离  "+r.escapes+" 次",820,38,690,22,BONE);
        button(GUIDE,"玩法 [H]",1234,38,121,false);
        if(r.active)button(ABANDON,"放弃",1362,38,104,false);
    }
    private void tabs(){
        if(r.active&&!v.inventory){
            text(g,r.route.title,176,117,KAI,33,GOLD);
            label(r.route.info,839,116,1080,22,BONE);
            return;
        }
        int n=v.groups.size(),w=Math.min(174,1250/Math.max(1,n));
        for(int i=0;i<n;i++){
            String tab=v.groups.get(i);
            button(GROUP+i,tab,720+(2*i-n+1)*w/2,115,w-12,v.group.equals(tab));
        }
    }
    private void footer(){
        rect(g,alpha(INK,.93),0,726,1440,84);
        rect(g,alpha(GOLD,.38),0,726,1440,1);
        label(v.salvage.hint(),720,749,1190,20,GOLD);
        label(r.active?"背包 "+r.used(r.bag)+" / "+r.bagSize+"    保险箱 "+r.used(r.safe)+" / "+r.safeSize+
                    "      已保护 "+r.protectedValue()+" 金     阵亡损失 "+r.risk()+" 金":r.summary(),720,782,1280,19,JADE);
    }
    private void list(){
        boolean room=r.active&&!v.inventory;
        int offset=room?435:42,span=room?966:1356;
        if(room){
            var m=r.route;
            var pic=switch(m.title){
                case "商店"->art.market;
                case "营地","篝火","传送阵"->art.maps[r.map];
                case "物资","锁门"->art.chest;
                default->art.omens[r.map];
            };
            box(44,164,362,478,GOLD,false);
            if(pic!=null){
                if(m.found()!=null){
                    var item=m.found();
                    Color rim=item.foil?JADE:item.card()?RANK[RaidCards.grade(item.code)]:item.value>=4000?RED:GOLD;
                    int raise=ui.reduced?0:Math.max(0,35-(int)((ui.clock-v.changed)/8));
                    glow(g,225,311,179,alpha(rim,.44));
                    if(item.card()){
                        cover(cardArt(item.code),74,226+raise,302,153);
                        line(g,rim,2,new Rectangle(74,226+raise,302,153));
                    }else sprite(art.loot(item),225,403+raise,264,206);
                    label(item.label(),225,195,320,21,rim);
                }else if(pic==art.chest)sprite(pic,225,467,326,280);
                else cover(pic,50,170,350,300);
            }
            rect(g,grad(356,alpha(INK,0),118,INK),50,356,350,118);
            text(g,m.title,225,490,KAI,36,GOLD);
            label("第 "+m.floor+" 层   ·   "+Raid.MAPS[r.map],225,541,332,20,BONE);
            label("携带总值  "+(r.protectedValue()+r.risk())+" 金",225,587,325,20,JADE);
        }
        int n=Math.min(v.limit,v.actions.size()-v.page*v.limit);
        int rows=v.limit/2,h=496/rows,w=span/2;
        for(int i=0;i<n;i++){
            int idx=v.page*v.limit+i;
            var a=v.actions.get(idx);
            boolean enabled=a.run()!=null;
            int x=offset+i%2*w,y=158+i/2*h;
            boolean hot=enabled&&hit(FIRST+idx,x,y,w-16,h-14);
            Color accent=a.label().startsWith("丢弃")||a.label().startsWith("放弃")?RED:
                    a.label().contains("撤离")||a.label().contains("保险箱")?JADE:GOLD;
            box(x,y,w-16,h-14,enabled?accent:MUTED,hot);
            if(enabled)gem(g,x+21,y+30,5,accent);
            label(a.displayLabel(),x+w/2-8,y+31,w-72,24,enabled?accent:MUTED);
            lines(a.detail(),x+w/2-8,y+(room?75:65),w-58,19,room?3:2,enabled?BONE:MUTED);
        }
        if(v.lastPage()>0){
            button(v.page==0?-1:PREV,"上一页",517,683,155,false);
            label((v.page+1)+"  /  "+(v.lastPage()+1),720,682,150,20,BONE);
            button(v.page==v.lastPage()?-1:NEXT,"下一页",923,683,155,false);
        }else if(room)label("可按 I 整理行囊，离开前请先拿取需要的战利品",720,685,1230,19,MUTED);
    }
    BufferedImage cardArt(int code){
        return art.raidCard(code,v.r.job);
    }
    BufferedImage smallCard(int code){
        return art.smallCard(code,v.r.job);
    }
    private void confirm(){
        ui.buttons.clear();
        rect(g,alpha(INK,.8),0,0,1440,810);
        box(330,241,780,338,GOLD,false);
        text(g,v.pending.displayLabel(),720,300,KAI,35,GOLD);
        lines(v.pending.detail(),720,366,695,22,3,BONE);
        button(NO,"取消 [Esc]",566,510,236,false);
        button(YES,"确认 [Enter]",874,510,236,true);
    }
    private void guide(){
        ui.buttons.clear();rect(g,alpha(INK,.9),0,0,1440,810);
        box(165,61,1110,680,GOLD,false);
        text(g,v.practice==null?"远征手记":"训练手记",720,124,BRUSH,48,GOLD);
        String[][] rows={
            {"出发","确认角色后选 1 张初始牌，再选地图。没有收藏品和实体牌也能直接出发。"},
            {"搜寻","每间房免费搜 3 次。威胁 20 触发追猎，60 封锁付费传送，100 开始倒计时。"},
            {"战斗","每回合抽 5 张，恢复 3 能量。数字键出牌，空格结束。剩余护盾通常会清空。"},
            {"遗物","K 免费三选一，最多激活 6 件。用封印石保留紫色以上遗物，常规出发可带 2 件。"},
            {"行囊","按 I 打开行囊，拖拽物品，按 R 旋转。临时牌要封印才能带走，保险箱防止阵亡损失。"},
            {"撤离","第 5、10 层可以带走战利品，第 15 层需击败首领。阵亡仅保留保险箱与投保装备。"},
            {"牌库","常规出发可带 3 张实体牌，合计最多 5 点。D / C / B / A / S 分别占 1 / 1 / 2 / 3 / 5 点。"},
            {"区域","第 1、6、11、16 层选路前按 X 探索区域，按 P 使用探索牌。Esc 保存离开，按 E 续玩。"}
        };
        if(v.practice!=null)rows=new String[][]{
            {"规则","训练不影响存档、战绩和库存。按 Esc 调整牌组，点击重来可以用相同的起手顺序再试。"},
            {"出牌","点击手牌或按数字键出牌，攻击牌也可拖向敌人。按空格结束回合。"},
            {"观察","悬停查看效果和伤害，按 D 查看牌组。左上方显示累计伤害与单回合最高伤害。"},
            {"搭配","切换流派后点击卡牌可自由混搭。套用预设会重置练习牌组。"},
            {"战士","狂怒流积怒后用碎岳爆发，蓄势流把增伤留给断金。"},
            {"刺客","连击流将千袭留到第三张，飞刃流先储存飞刃再打出骤雨。"},
            {"法师","雷鸣流放电能穿透护盾，星轨流积星后打出流星雨。"},
            {"遗物","可试用一件遗物。贪婪魔戒按携带 3000 金计算。"}
        };
        if(r!=null&&r.active&&r.route.zone!=null)rows=new String[][]{
            {"移动","点击青色相邻地点移动，每次消耗 1 回合。可回头，已搜索的物品不会刷新。"},
            {"侦察","侦察揭开附近迷雾并记录相邻冒险者的生命、物资估值和招牌卡。"},
            {"相遇","进入红签地点可以交易、交换情报、付费劝离或决斗。也可直接离开。"},
            {"探索","P 查看探索牌，K 查看遗物。疾行节省移动回合，寻宝标出当前物资最值钱的地点。"},
            {"决斗","双方每回合 3 能量、抽 5 张。对方计划保密，回合后公开出牌顺序。"},
            {"逃离","对方低血或带着贵重物品时可能撤离。冻结可拖延一轮。胜利后可搜真实行囊。"},
            {"时间","一场决斗消耗 2 回合。第 11 回合起威胁上升，第 31 回合起每步损失 3 点生命。"},
            {"出口","返回主路继续远征，本段区域关闭。右上角地下通道可撤离归仓，深渊除外。"}
        };
        for(int i=0;i<rows.length;i++){
            label(rows[i][0],274,205+56*i,133,22,JADE);
            label(rows[i][1],786,205+56*i,885,21,BONE);
        }
        button(GUIDE,"返回 [Esc]",720,674,256,true);
    }
}
