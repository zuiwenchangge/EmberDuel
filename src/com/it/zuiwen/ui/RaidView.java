package com.it.zuiwen.ui;

import java.util.*;
import java.sql.SQLException;
import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.Graphics2D;
import com.it.zuiwen.db.SaveStore;
import static com.it.zuiwen.ui.Sound.Cue.*;

/** Binds the current revision to its actions. Never expose a speculative transfer to the player. */
final class RaidView {
    static final int OPEN=138,BACK=201,BAG=202,ABANDON=203,YES=204,NO=205,PREV=206,NEXT=207,
            GUIDE=208,RELOAD=209,LOCATE=210,DECK=211, REGION=212, RELICS=213, SKILLS=214, GROUP=300, NODE=400,DECK_CARD=500,FIRST=1000;
    static final int PICK_HERO=220,VAULT=221,CHANGE_CARD=222,TAKE_CARD=223,LIBRARY=224,PACK_DONE=225,
            ITEM=230,DROP=250,PER_PAGE=12;
    enum Step { HERO, STARTER, PACK, STORAGE }
    Step step=Step.HERO;
    int selected,prize; // 0 为战利品总览，-1 为临时牌，其余为掉落序号 + 1
    final ArrayList<RaidItem> supplies=new ArrayList<>();
    final RaidFilter filter=new RaidFilter();
    final GamePanel ui;
    final RaidPaint paint;
    final SalvageView salvage;
    final CityView city=new CityView(this);
    boolean cityOpen;
    private GamePanel.Screen origin;
    private SaveStore db;
    Raid r;
    private long revision;
    boolean inventory,guide,homeVault,library,cardOpen;
    static final int DRAW_PILE=215, DISCARD_PILE=216;
    boolean deckOpen;
    int deckSource=DECK;
    java.util.List<Integer> pileCards=java.util.List.of();
    int deckCount(){return deckSource==DECK?r.deck.size():pileCards.size();}
    int deckIndex=-1;
    String error="",group="";
    int page,limit=8;
    int mapOffset;
    long changed;
    CombatMotion motion;
    private final double[] lift=new double[10],shift=new double[10];
    CardDeal.Slot pose(CardDeal.Slot s,int i){
        if(ui.reduced||motion!=null||opening!=null)return s;
        return new CardDeal.Slot(s.x()+(int)Math.round(shift[i]),s.y()-(int)Math.round(lift[i]),s.angle(),s.width());
    }
    private void settleHand(long dt){
        int hover=held>=0?held:ui.focus-FIRST;
        boolean show=battle()&&motion==null&&opening==null&&!deckOpen&&pending==null&&!guide&&!ui.busy&&
                hover>=0&&hover<r.route.fight.hand.size();
        double k=show?1-Math.exp(-dt/46.):1;
        for(int i=0;i<lift.length;i++){
            int d=i-hover;
            double gap=show?Integer.signum(d)*Math.max(0,33-7*Math.abs(d)):0;
            shift[i]+=(gap-shift[i])*k;
            lift[i]+=((show&&d==0?24:0)-lift[i])*k;
        }
    }
    int held=-1,grabX,grabY;
    boolean aiming;
    boolean grab(){
        if(!battle()||deckOpen||pending!=null||guide||ui.busy||motion!=null)return false;
        int i=ui.focus-FIRST;
        var f=r.route.fight;
        if(!f.playable(i)||RaidCards.kind(f.hand.get(i))!=RaidCards.Kind.ATTACK)return false;
        held=i;grabX=ui.pointerX;grabY=ui.pointerY;
        return true;
    }
    boolean aimed(){
        return ui.pointerX>=935&&ui.pointerX<=1290&&ui.pointerY>=155&&ui.pointerY<=580;
    }
    void drag(int x,int y){
        ui.pointerX=x;ui.pointerY=y;
        aiming|=Math.abs(x-grabX)+Math.abs(y-grabY)>12;
        ui.repaint();
    }
    void release(){
        int slot=held;
        boolean play=!aiming||aimed();
        cancelGrab();
        if(play&&slot>=0&&battle()&&!deckOpen&&!guide&&pending==null)ui.activate(FIRST+slot);
    }
    void cancelGrab(){
        held=-1;aiming=false;ui.focus=-1;ui.repaint();
    }
    BattleNumber fading;
    int fadeAge;
    CardDeal opening;
    int openingAge,fadeLane;
    void dealOpening(){
        int n=r.route.fight.hand.size();
        opening=ui.reduced||n==0?null:new CardDeal(0,n,true);
        openingAge=0;
    }
    void tickMotion(long dt){
        settleHand(dt);
        if(fading!=null&&(ui.reduced||(fadeAge+=dt)>=BattleNumber.LIFE))fading=null;
        if(opening!=null&&(ui.reduced||(openingAge+=dt)>=opening.duration))opening=null;
        if(motion!=null&&motion.advance(dt,ui.sound)){
            fadeAge=motion.age-motion.lastImpact();
            fadeLane=motion.extra()/Combo.GAP%2;
            if(battle()&&fadeAge<BattleNumber.LIFE)fading=motion.changes;
            motion=null;
            ui.buttons.clear();ui.focus=-1;
        }
    }
    final ArrayList<RaidAction> actions=new ArrayList<>();
    final ArrayList<String> groups=new ArrayList<>();
    RaidAction pending;
    int pendingId;
    RaidView(GamePanel ui,Art art){this.ui=ui;paint=new RaidPaint(this,art);salvage=new SalvageView(this,art);}

    Practice practice;
    void openPractice(){
        practice=new Practice();
        db=null;homeVault=cityOpen=false;error="";
        ui.showScreen(GamePanel.Screen.RAID);
        editPractice();
    }
    void editPractice(){
        salvage.clear();actions.clear();supplies.clear();groups.clear();
        pending=null;deckOpen=false;deckIndex=-1;reset();
        r=new Raid();r.job=practice.job;
        ui.sound.battle(false);invalidate();
    }
    void leavePractice(){
        practice=null;r=null;
        ui.showScreen(GamePanel.Screen.HOME);
        invalidate();
    }
    void openCity(SaveStore store){
        city.reset();
        open(store,true,true);
    }
    void open(SaveStore store){
        open(store,false,false);
    }
    void openVault(SaveStore store,boolean cards){
        library=cards;
        open(store,true,false);
    }
    private void open(SaveStore store,boolean vault,boolean visitCity){
        practice=null;
        cityOpen=visitCity;
        homeVault=vault;
        origin=ui.screen;db=store;
        ui.showScreen(GamePanel.Screen.RAID);
        inventory=guide=false;group="";page=0;
        load();
    }
    private void load(){
        salvage.clear();
        deckOpen=false;deckIndex=-1;
        r=null;pending=null;error="";ui.busy=true;invalidate();
        new SwingWorker<Raid,Void>(){
            long ver;
            protected Raid doInBackground()throws Exception{
                var e=db.readRaid();
                if(e==null)return new Raid();
                ver=e.revision();
                return RaidCodec.decode(e.payload());
            }
            protected void done(){
                ui.busy=false;
                try{r=get();revision=ver;ui.journal.observeRaid(r,revision);reset();refresh();}
                catch(Exception e){fail(e);}
            }
        }.execute();
    }
    private void invalidate(){
        held=-1;aiming=false;
        ui.buttons.clear();ui.focus=-1;ui.repaint();
    }
    private void reset(){
        cardOpen=inventory=guide=false;group="";page=0;motion=null;opening=null;fading=null;
        step=homeVault?Step.STORAGE:Step.HERO;selected=prize=0;
        filter.reset();
    }
    private void fail(Exception e){
        Throwable cause=e.getCause()==null?e:e.getCause();
        if(cause instanceof SQLException sql&&"40001".equals(sql.getSQLState()))
            error="另一窗口已更新远征，请重新载入。";
        else if(cause instanceof IllegalArgumentException||cause instanceof IllegalStateException)
            error=Objects.toString(cause.getMessage(),"当前无法执行该操作");
        else {
            error=r==null?"读取远征失败，原存档已保留。":"未能确认保存结果，请重新载入后继续。";
            if(!(cause instanceof java.io.IOException))cause.printStackTrace();
        }
        invalidate();
    }
    private ArrayList<RaidAction> choices(Raid model){
        var all=new ArrayList<RaidAction>();
        if(cityOpen)return city.actions(model);
        if(model.active&&!inventory){
            var m=model.route;
            if(m.searching()&&m.remaining()>0)m.searchChoices(all,Math.min(salvage.pick,m.remaining()-1));
            else m.actions(all);
        }else{
            model.actions(all);
            if(inventory&&model.active)model.detailActions(all,salvage.selected);
        }
        return all;
    }
    private void refreshSupplies(){
        RaidItem previous=step==Step.STORAGE&&selected<supplies.size()?supplies.get(selected):null;
        supplies.clear();
        if(step==Step.STORAGE)filter.apply(r.vault,supplies,library);
        else for(var i:r.vault)if(!i.slot.isEmpty())supplies.add(i);
        if(previous!=null)for(int i=0;i<supplies.size();i++)
            if(supplies.get(i).id==previous.id){selected=i;break;}
        selected=Math.min(selected,Math.max(0,supplies.size()-1));
        page=selected/PER_PAGE;
    }
    void refresh(){
        mapOffset=0;
        if(cityOpen){
            actions.clear();groups.clear();supplies.clear();
            actions.addAll(city.actions(r));city.refresh();invalidate();return;
        }
        // 远征中从主页查仓库，完全隔离局内动作、战斗快捷键和搜索动画。
        if(homeVault&&r.active){
            actions.clear();groups.clear();
            refreshSupplies();
            invalidate();return;
        }
        if(!r.active||!r.route.inventoryAllowed())inventory=false;
        salvage.sync();
        var all=choices(r);
        groups.clear();
        for(var a:all)if(!groups.contains(a.group()))groups.add(a.group());
        if(!groups.contains(group)){group=groups.isEmpty()?"":groups.get(0);page=0;}
        actions.clear();
        for(var a:all)if(!r.active||group.equals(a.group()))actions.add(a);
        if(!r.active)refreshSupplies();
        else supplies.clear();
        limit=r.active&&!inventory&&r.route.fight==null?6:8;
        page=Math.min(page,lastPage());
        ui.sound.battle(r.active&&r.route.fight!=null);
        invalidate();
    }
    int lastPage(){
        if(inventory&&group.equals("遗物"))return Math.max(0,(KitPaint.tiles(actions).size()-1)/6);
        return homeVault||!r.active?(supplies.size()-1)/PER_PAGE:Math.max(0,(actions.size()-1)/limit);}
    boolean battle(){return !homeVault&&r!=null&&r.active&&r.route.fight!=null;}
    boolean onMap(){return !homeVault&&r!=null&&r.active&&!inventory&&r.route.choosing();}
    boolean selecting(){return practice==null&&r!=null&&!r.active&&step==Step.HERO;}
    boolean spoils(){return !homeVault&&r!=null&&r.active&&!inventory&&r.route.title.equals("战利品");}
    private void show(Step next){
        if(next==Step.STORAGE){filter.reset();supplies.clear();}
        step=next;selected=page=0;refresh();
    }
    void pageBy(int delta){
        if(motion!=null)return;
        if(cityOpen){
            if(!ui.busy&&r!=null&&pending==null&&error.isEmpty())city.pageBy(delta);
            return;
        }
        if(deckOpen){
            if(deckIndex>=0){
                deckIndex=Math.floorMod(deckIndex+delta,deckCount());
                invalidate();
            }
            return;
        }
        if(ui.busy||cardOpen||pending!=null||guide||r==null||battle()||!homeVault&&salvage.room()||spoils())return;
        if(!r.active&&(step==Step.STARTER||step==Step.HERO))return;
        if(r.active&&r.route.zone!=null&&!inventory)return;
        if(onMap()){
            mapOffset=RaidScroll.offset(r.route,mapOffset-delta*RaidScroll.STEP);
            invalidate();return;
        }
        int to=Math.max(0,Math.min(lastPage(),page+delta));
        if((homeVault||!r.active)&&to!=page)selected=to*PER_PAGE;
        page=to;invalidate();
    }
    int starterId(int slot){return FIRST+(slot<3?6+slot:actions.size()-6+slot);}
    void key(int k){
        if(held>=0){if(k==KeyEvent.VK_ESCAPE)cancelGrab();return;}
        if(ui.busy||motion!=null)return;
        if(practice!=null&&(!r.active||practice.ended(r))){practice.key(this,k);return;}
        if(cityOpen&&pending==null&&r!=null){
            if(k==KeyEvent.VK_ESCAPE)click(BACK);
            else if(error.isEmpty())city.key(k);
            return;
        }
        if(k==KeyEvent.VK_D){click(DECK);return;}
        if(deckOpen){
            if(k==KeyEvent.VK_ESCAPE)click(BACK);
            else if(k==KeyEvent.VK_LEFT)pageBy(-1);
            else if(k==KeyEvent.VK_RIGHT)pageBy(1);
            return;
        }
        if(salvage.scanning()){
            if(k==KeyEvent.VK_SPACE||k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_ENTER)salvage.skip();
            return;
        }
        if(k==KeyEvent.VK_K||k==KeyEvent.VK_P){click(k==KeyEvent.VK_K?RELICS:SKILLS);return;}
        if(k==KeyEvent.VK_R&&salvage.grid()){salvage.rotate();return;}
        if(k==KeyEvent.VK_ESCAPE)click(BACK);
        else if(k==KeyEvent.VK_ENTER&&pending!=null)click(YES);
        else if(k==KeyEvent.VK_I)click(BAG);
        else if(k==KeyEvent.VK_H)click(GUIDE);
        else if(k==KeyEvent.VK_M){ui.sound.toggleEffects();ui.repaint();}
        else if(selecting()&&pending==null&&!guide){
            if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3)click(FIRST+3+k-KeyEvent.VK_1);
            else if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_RIGHT)
                click(FIRST+3+Math.floorMod(r.job+(k==KeyEvent.VK_LEFT?-1:1),3));
            else if(k==KeyEvent.VK_ENTER)click(PICK_HERO);
        }
        else if(r!=null&&!r.active&&pending==null&&!guide){
            if(step==Step.STARTER){
                if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_6)click(starterId(k-KeyEvent.VK_1));
            }else if(step==Step.PACK&&k==KeyEvent.VK_ENTER)click(FIRST+11);
            else if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_RIGHT)pageBy(k==KeyEvent.VK_LEFT?-1:1);
        }
        else if(!homeVault&&salvage.room()&&r.route.remaining()==0&&pending==null&&!guide){
            int i=k-KeyEvent.VK_1;
            if(i>=0&&i<actions.size()-1&&actions.get(i).run()!=null)click(FIRST+i);
        }
        else if(onMap()&&pending==null&&!guide){
            if(k==KeyEvent.VK_X)click(REGION);
            else if(k==KeyEvent.VK_UP||k==KeyEvent.VK_LEFT)pageBy(-1);
            else if(k==KeyEvent.VK_DOWN||k==KeyEvent.VK_RIGHT)pageBy(1);
            else if(k==KeyEvent.VK_SPACE||k==KeyEvent.VK_HOME)click(LOCATE);
            else if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_4)click(FIRST+k-KeyEvent.VK_1);
        }
        else if(k==KeyEvent.VK_LEFT)pageBy(-1);
        else if(k==KeyEvent.VK_RIGHT)pageBy(1);
        else if(battle()&&pending==null&&!guide){
            if(k==KeyEvent.VK_SPACE)click(FIRST+r.route.fight.hand.size());
            if(k>=KeyEvent.VK_0&&k<=KeyEvent.VK_9){
                int i=(k-KeyEvent.VK_0+9)%10;
                if(i<r.route.fight.hand.size())click(FIRST+i);
            }
        }
    }
    void click(int id){
        if(ui.busy||motion!=null)return;
        opening=null;fading=null;
        if(practice!=null&&(!r.active||practice.ended(r))){practice.click(this,id);return;}
        if(id==PACK_DONE&&step==Step.STORAGE&&!homeVault)id=BACK;
        // 仅切换视图，保留地图滚动、战利品选择与行囊页，不重建远征动作。
        if(deckOpen){
            if(id==DECK||id==BACK){
                deckOpen=id==BACK&&deckIndex>=0;
                deckIndex=-1;
                invalidate();
            }else if(deckIndex<0&&id>=DECK_CARD&&id<DECK_CARD+deckCount()){
                deckIndex=id-DECK_CARD;
                invalidate();
            }else if(id==PREV||id==NEXT)pageBy(id==PREV?-1:1);
            return;
        }
        if(id==DECK||id==DRAW_PILE||id==DISCARD_PILE){
            if(r!=null&&r.active&&!homeVault&&!guide&&!cardOpen&&pending==null&&!salvage.drag&&error.isEmpty()){
                if(id!=DECK){
                    if(!battle())return;
                    var f=r.route.fight;
                    // 战斗只保存牌号。复制后再整理，既保留重复牌，也不改变实际抽取顺序。
                    var copy=new ArrayList<>(id==DRAW_PILE?f.draw:f.discard);
                    if(id==DRAW_PILE)copy.sort(java.util.Comparator.comparingInt(RaidCards::cost).thenComparingInt(Integer::intValue));
                    else java.util.Collections.reverse(copy);
                    pileCards=copy;
                }
                deckSource=id;
                deckOpen=true;
                invalidate();
            }
            return;
        }
        if(salvage.scanning()){if(id==SalvageView.SKIP||id==BACK)salvage.skip();return;}
        if(pending!=null){
            if(id!=BACK&&id!=NO&&id!=YES)return;
            pending=null;invalidate();
            if(id==YES)submit(pendingId);
            return;
        }
        if(guide){if(id==GUIDE||id==BACK){guide=false;invalidate();}return;}
        if(practice!=null&&id!=GUIDE){practice.click(this,id);return;}
        if(cardOpen){
            if(id==BACK){cardOpen=false;invalidate();return;}
            if(id<FIRST||r.active||id-FIRST>=actions.size()
                    ||actions.get(id-FIRST).item()!=supplies.get(selected))return;
        }
        if(id==BACK){
            if(inventory&&r!=null){click(BAG);return;}
            if(spoils()&&prize!=0){prize=0;invalidate();return;}
            if(!homeVault&&r!=null&&!r.active&&!selecting()){
                show(switch(step){case STORAGE->Step.PACK;case PACK->Step.STARTER;default->Step.HERO;});
                return;
            }
            // 选角页按 E 进入远征后，不能带着进行中的远征返回爬塔配点流程。
            if(origin==GamePanel.Screen.JOBS&&r!=null&&r.active)origin=GamePanel.Screen.HOME;
            ui.showScreen(origin);r=null;db=null;actions.clear();supplies.clear();homeVault=cityOpen=false;return;
        }
        if(id==RELOAD){load();return;}
        if(id==RELICS||id==SKILLS){
            if(r==null||!r.active||homeVault||!r.route.inventoryAllowed()||salvage.drag||!error.isEmpty())return;
            String tab=id==RELICS?"遗物":"探索牌";
            if(inventory&&group.equals(tab)){click(BAG);return;}
            inventory=true;group=tab;page=0;refresh();return;
        }
        if(id==REGION&&onMap()&&r.route.canExplore()){submit(-1,copy->copy.route.explore());return;}
        if(id==LOCATE&&onMap()){mapOffset=0;invalidate();return;}
        if(r==null)return;
        if(homeVault&&id==OPEN){
            if(ui.confirmRaidEntry())return;
            homeVault=false;cityOpen=false;
            load();
            return;
        }
        if(cityOpen){
            if(error.isEmpty())city.click(id);
            return;
        }
        if(id==CityView.EXHIBIT&&homeVault&&!r.active&&selected<supplies.size()){
            var item=supplies.get(selected);
            if(item.kind.equals("treasure")&&item.code>0&&item.code<=21){
                city.reset();city.section=(item.code-1)%3;city.index=(item.code-1)/3;
                cityOpen=true;refresh();
            }
            return;
        }
        if(!homeVault&&salvage.handle(id))return;
        if(id==GUIDE){guide=true;invalidate();return;}
        if(homeVault||!r.active){
            if(step==Step.STORAGE&&filter.select(id,library)){
                selected=page=0;supplies.clear();refreshSupplies();invalidate();return;
            }
            if(id==PICK_HERO&&selecting()){show(Step.STARTER);return;}
            if(id==CHANGE_CARD&&step==Step.PACK){show(Step.STARTER);return;}
            if((id==VAULT||id==LIBRARY)&&(step==Step.PACK||step==Step.STORAGE)){
                library=id==LIBRARY;show(Step.STORAGE);return;
            }
            if(id>=ITEM&&id<ITEM+PER_PAGE&&page*PER_PAGE+id-ITEM<supplies.size()){
                selected=page*PER_PAGE+id-ITEM;
                cardOpen=step==Step.STORAGE&&library;
                invalidate();return;
            }
        }
        if(homeVault&&r.active){
            if(id==NEXT||id==PREV)pageBy(id==NEXT?1:-1);
            return;
        }
        if(spoils()){
            if(id==TAKE_CARD&&r.route.rewardCount()>0){prize=-1;invalidate();return;}
            if(id>=DROP&&id<DROP+r.route.remaining()){prize=id-DROP+1;invalidate();return;}
        }
        if(id==BAG){
            if(r.active&&r.route.inventoryAllowed()){
                inventory=!inventory;group="";page=0;refresh();
            }
            return;
        }
        if(id==NEXT||id==PREV){pageBy(id==NEXT?1:-1);return;}
        if(r.active&&id>=GROUP&&id<GROUP+groups.size()){
            group=groups.get(id-GROUP);page=0;refresh();return;
        }
        if(id==ABANDON&&r.active){
            pending=new RaidAction("","放弃本次远征","按阵亡结算。未保护物品和金币会丢失，保险箱与投保装备会保留。",null,true);
            pendingId=id;invalidate();return;
        }
        if(id>=NODE&&id<NODE+4)id=FIRST+id-NODE;
        int index=id-FIRST;
        if(index<0||index>=actions.size())return;
        var a=actions.get(index);
        if(!r.active){
            if(selecting()&&(index<3||index>5))return;
            if(step==Step.STARTER){
                if(index<6||index>8&&index<actions.size()-3)return;
                if(a.run()==null){show(Step.PACK);return;}
            }
            if(index==10&&!r.wanderer&&(r.carry>0||!supplies.isEmpty())){
                pending=new RaidAction("","切换至流浪者","取消本次带入和投保，金币、物品与卡牌都留在营地。",null,true);
                pendingId=id;invalidate();return;
            }
        }
        if(a.run()==null)return;
        if(a.confirm()){pending=a;pendingId=id;invalidate();return;}
        submit(id);
    }
    void move(long item,boolean safe,int cell,boolean turned){
        submit(-1,copy->{
            if(!RaidGrid.move(copy,item,safe,cell,turned))throw new IllegalStateException("此处无法放置");
        });
    }
    private void submit(int id){submit(id,null);}
    private void submit(int id,java.util.function.Consumer<Raid> movement){
        error="";
        if(battle()&&id>=FIRST&&!ui.reduced){
            motion=new CombatMotion(r,id-FIRST);
            ui.sound.play(PLAY);
        }
        ui.busy=true;invalidate();
        // 只对副本执行动作。保存失败时保留旧状态，重试同一动作仍受数据库版本约束。
        new SwingWorker<Raid,Void>(){
            RaidFight resolved;
            protected Raid doInBackground()throws Exception{
                Raid copy=RaidCodec.decode(RaidCodec.encode(r));
                // 结算可能清空 route 或 fight，保留副本上的最终数值供演出使用。
                if(copy.active)resolved=copy.route.fight;
                boolean validBefore=RaidGrid.arrange(copy,false);
                if(movement!=null)movement.accept(copy);
                else if(id==ABANDON)copy.finish(false);
                else{
                    var same=choices(copy).stream().filter(a->!copy.active||a.group().equals(group)).toList();
                    RaidAction a=same.get(id-FIRST);
                    if(!a.label().equals(actions.get(id-FIRST).label()))throw new IllegalStateException("选项已变化，请重新载入。");
                    a.run().run();
                }
                if(!RaidGrid.arrange(copy,false)&&validBefore)
                    throw new IllegalArgumentException("物品形状无法放入，请调整行囊或腾出空间。");
                if(copy.active&&!r.active)ui.journal.depart(revision,copy);
                else db.writeRaid(revision,RaidCodec.encode(copy));
                return copy;
            }
            protected void done(){
                ui.busy=false;
                try{
                    Raid next=get();
                    RaidFight before=battle()?r.route.fight:null;
                    RaidFight after=next.active?next.route.fight:null;
                    boolean transition=next.active!=r.active;
                    boolean won=before!=null&&after==null&&next.active;
                    boolean searched=(salvage.room()||r.active&&r.route.zone!=null&&!inventory)&&r.route.remaining()==0&&next.active&&next.route.searching()&&next.route.remaining()>0;
                    int dealt=before!=null&&after!=null?before.enemyHp-after.enemyHp:0;
                    int taken=before!=null&&after!=null?before.hp-after.hp:0;
                    var cue=transition?(next.active?DEAL:next.escapes>r.escapes?WIN:LOSE):
                            won?WIN:after!=null&&before==null?TOLL:dealt>0?CUT:taken>0?HURT:taken<0?HEAL:
                            after!=null?GUARD:next.active&&!inventory&&next.route.found()!=null?CHIMES:PLAY;
                    if(transition||next.active&&!inventory)resetPage();
                    if(transition){step=Step.HERO;selected=0;}
                    else if(!next.active&&step==Step.STARTER){step=Step.PACK;selected=0;}
                    if(transition||next.active&&!inventory)prize=0;
                    if(cardOpen){
                        cardOpen=actions.get(id-FIRST).label().equals("鉴定封印牌");
                        if(cardOpen&&filter.type==5)filter.type=0;
                    }
                    if(cityOpen)city.receipt(next);
                    r=next;revision++;changed=ui.clock;
                    ui.journal.observeRaid(r,revision);
                    if(motion!=null)motion.resolve(resolved,!motion.scene.kit.spent&&next.kit.spent);
                    else if(searched)salvage.begin();
                    else ui.sound.play(salvage.room()?PLAY:cue);
                    if(before==null&&after!=null)dealOpening();
                    refresh();
                }catch(Exception e){motion=null;fail(e);}
            }
        }.execute();
    }
    private void resetPage(){group="";page=0;inventory=false;}
    void paint(Graphics2D g){paint.draw(g);}
}
