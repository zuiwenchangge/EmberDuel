package com.it.zuiwen.ui;

import com.it.zuiwen.db.Accounts;
import com.it.zuiwen.db.DbSettings;
import com.it.zuiwen.db.MySqlAccounts;
import com.it.zuiwen.db.SqliteAccounts;
import com.it.zuiwen.db.SaveStore.Slot;
import com.it.zuiwen.domain.User;
import java.nio.file.Files;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Random;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.Sound.Cue.*;

public final class GamePanel extends JPanel {
    enum Screen { PLAY, MENU, HELP, STATS, LOGIN, REGISTER, DATABASE, WIN, LOSE, BAG, FIND, PHONE, RESET, BIND, ROUTE, JOBS, PROFILE, SAVES, CAREER, SHOP, STYLES, CATALOG, RAID, HOME, OPTIONS }
    final RaidView raid;
    final CatalogView catalog;
    private Screen catalogReturn;
    private Screen styleReturn;
    String receipt="";
    int speed=1;
    private final WindowMode display;
    private long lastFrame;
    private static final int SLEEP=120;
    public void showWindow(JFrame frame){display.showWindow(frame);}
    boolean fullscreen(){
        return SwingUtilities.getWindowAncestor(this) instanceof JFrame frame&&frame.isUndecorated();
    }
    void toggleWindow(){
        if(!(SwingUtilities.getWindowAncestor(this) instanceof JFrame frame)||display.switching)return;
        display.toggle(frame);
        lastFrame=System.nanoTime();
        buttons.clear();
        revalidate();repaint();
    }
    private final CareerView career;
    private Screen careerReturn;
    private String badgeNotice="";
    Journal journal;
    boolean readFailed,confirmSave;
    private int journeyTarget=-1;
    private boolean droppingRaid;
    private Screen saveReturn;
    private String saveFailure="";
    private boolean saving;
    private boolean saveConflict;
    private int food;
    private String verifiedPhone="";
    Screen screen=Screen.REGISTER;
    final Random rng;
    Duel d;
    Tower tower;
    private final TowerView towerView;
    final HeroView heroView;
    Loadout.Job job=Loadout.Job.WARRIOR;
    final Arena arena;
    final Chronicle chronicle;
    final TransferView transfer=new TransferView(this);
    final Sound sound;
    double cardAngle;
    private double pointerAngle;
    private long lastPick=-100;
    final LinkedHashMap<Integer,Rectangle> buttons=new LinkedHashMap<>();
    int focus=-1,card,result,step;
    int shadowHit,secondHit;
    boolean doubleReply;
    int replyStart(){return 770+(shadowHit>0?Combo.GAP:0);}
    int replyImpact(){return replyStart()+265;}
    int pointerX=-1,pointerY=-1;
    boolean intro, acting, reduced;
    long elapsed, clock, pageAge=1000;
    boolean animatePages;
    private final double[] highlights=new double[HomeView.CONFIRM+1];
    double hot(int id) {
        if(reduced || !animatePages)return focus==id?1:0;
        return highlights[id];
    }
    double reveal() {
        return reduced || !animatePages?1:1-Math.pow(1-clamp(pageAge/260.),3);
    }
    final int[] points=new int[3];
    private volatile Accounts accounts;
    private DbSettings settings;
    boolean local;
    private boolean switchingLocal;
    private Screen returnTo;
    boolean busy,remember,createDatabase=true;
    final Login validator=new Login();
    final JTextField name=new JTextField(),code=new JTextField();
    final JPasswordField pass=new JPasswordField(),again=new JPasswordField();
    final JTextField port=new JTextField("3306"), database=new JTextField("ember_duel"), dbUser=new JTextField();
    final JPasswordField dbPassword=new JPasswordField();
    final JTextField phone=new JTextField();
    final JTextField[] fields={name,phone,pass,again,code,port,database,dbUser,dbPassword};
    String codeText="", message="", player="";
    private final java.util.Map<String,Integer> mistakes=new java.util.HashMap<>();

    /** 后台只解码素材并合成音效。待事件线程取得工厂后，才创建 Swing 控件。 */
    public static Supplier<GamePanel> prepare(BufferedImage welcome,WindowMode display){
        Art art=new Art(welcome);
        Sound sound=new Sound();
        return ()->new GamePanel(new Random(),null,art,sound,display);
    }
    public GamePanel() { this(new Random(),null); }
    GamePanel(Random rng,Accounts accounts) {
        this(rng,accounts,new Art(),new Sound(),new WindowMode());
    }
    private GamePanel(Random rng,Accounts accounts,Art art,Sound sound,WindowMode display) {
        this.display=display;
        this.sound=sound;
        this.accounts=accounts;
        local=accounts==null?DbSettings.localMode():accounts instanceof SqliteAccounts;
        this.rng=rng;
        arena=new Arena(this,art);
        raid=new RaidView(this,art);
        chronicle=new Chronicle(this);
        towerView=new TowerView(this);
        addMouseWheelListener(e->{
            if(journeyTarget>=0)return;
            int dir=Integer.signum(e.getWheelRotation());
            if(screen==Screen.RAID)raid.pageBy(dir);
            else if(screen==Screen.ROUTE)towerView.scroll(-dir);
        });
        heroView=new HeroView(this);
        career=new CareerView(this);
        catalog=new CatalogView(this);
        setBackground(Color.BLACK);
        setFocusable(true);setLayout(null);setFocusTraversalKeysEnabled(false);
        for(JTextField field:fields) {
            field.setVisible(false);
            field.setForeground(BONE);field.setOpaque(false);field.setCaretColor(GOLD);
            field.setSelectionColor(c(0x8a4126));field.setSelectedTextColor(BONE);
            field.setBorder(BorderFactory.createEmptyBorder(0,5,0,5));
            field.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e){repaint();}
                public void focusLost(FocusEvent e){repaint();}
            });
            field.addActionListener(e->{
                if(field==port)database.requestFocusInWindow();
                else if(field==database)dbUser.requestFocusInWindow();
                else if(field==dbUser)dbPassword.requestFocusInWindow();
                else if(field==dbPassword)activate(17);
                else if(field==name && screen==Screen.REGISTER)phone.requestFocusInWindow();
                else if(field==phone && screen==Screen.REGISTER || field==name && screen==Screen.LOGIN)pass.requestFocusInWindow();
                else if(field==pass)(screen==Screen.LOGIN?code:again).requestFocusInWindow();
                else submit();
            });
            field.getInputMap().put(KeyStroke.getKeyStroke("ESCAPE"),"return");
            field.getActionMap().put("return",new AbstractAction() {
                public void actionPerformed(ActionEvent e) {back();}
            });
            add(field);
        }
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                // Alt+Enter 只处理窗口，不同时触发选中的手牌或选项。
                if(e.isAltDown()&&e.getKeyCode()==KeyEvent.VK_ENTER)return;
                key(e.getKeyCode());
            }
        });
        MouseAdapter mouse=new MouseAdapter() {
            private boolean gridMouse(MouseEvent e){
                if(screen!=Screen.RAID||scale()<=0)return false;
                return raid.salvage.pointer(e.getID(),(int)((e.getX()-left())/scale()),(int)((e.getY()-top())/scale()));
            }
            private boolean battleDrag(MouseEvent e){
                if(screen!=Screen.RAID||raid.held<0||scale()<=0)return false;
                raid.drag((int)((e.getX()-left())/scale()),(int)((e.getY()-top())/scale()));
                return true;
            }
            public void mouseDragged(MouseEvent e){if(!battleDrag(e))gridMouse(e);}
            public void mouseReleased(MouseEvent e){
                if(!SwingUtilities.isLeftMouseButton(e))return;
                if(battleDrag(e))raid.release();else gridMouse(e);
            }
            public void mouseMoved(MouseEvent e) {point(e);}
            public void mouseExited(MouseEvent e) {pointerX=pointerY=focus=-1;towerView.clearPreview();repaint();}
            public void mousePressed(MouseEvent e) {
                if(!SwingUtilities.isLeftMouseButton(e))return;
                if(gridMouse(e))return;
                if(chronicle.playing()){chronicle.skip();return;}
                if(intro) {intro=false;repaint();return;}
                point(e);
                if(screen==Screen.RAID&&raid.grab())return;
                if(focus!=-1)activate(focus);
            }
        };
        addMouseListener(mouse);addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter(){
            public void focusLost(FocusEvent e){if(raid.held>=0)raid.cancelGrab();}
        });
        Action displayAction=new AbstractAction(){
            public void actionPerformed(ActionEvent e){toggleWindow();}
        };
        getActionMap().put("full",displayAction);
        for(String shortcut:new String[]{"F11","alt ENTER"}){
            KeyStroke stroke=KeyStroke.getKeyStroke(shortcut);
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(stroke,"full");
            for(var field:fields){
                field.getInputMap().put(stroke,"full");
                field.getActionMap().put("full",displayAction);
            }
        }
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("alt 3"),"recover");
        getActionMap().put("recover",new AbstractAction(){
            public void actionPerformed(ActionEvent e){activate(26);}
        });
        showScreen(Screen.REGISTER);
        if(accounts==null && Files.isRegularFile(DbSettings.FILE)) {
            try {
                settings=DbSettings.load(DbSettings.FILE);
                port.setText(""+settings.port());database.setText(settings.database());
                dbUser.setText(settings.user());createDatabase=false;
                remember=!settings.protectedPassword().isEmpty();
            } catch (java.io.IOException|IllegalArgumentException e) {
                if(!local)message="配置读取失败，请重新设置 MySQL 或选择本地模式";
            }
        }
    }

    public void start() {
        animatePages=true;pageAge=0;
        sound.start();
        lastFrame=System.nanoTime();
        Timer frames=new Timer(20,e->{
            Window window=SwingUtilities.getWindowAncestor(this);
            boolean active=isShowing()&&window!=null&&window.isActive()&&
                    (!(window instanceof Frame f)||(f.getExtendedState()&Frame.ICONIFIED)==0);
            int delay=frameDelay(active);
            Timer timer=(Timer)e.getSource();
            if(timer.getDelay()!=delay)timer.setDelay(delay);
            long now=System.nanoTime();
            long dt=Math.min(95,(now-lastFrame)/1_000_000);
            lastFrame=now-(now-lastFrame)%1_000_000;
            if(!display.switching&&delay!=SLEEP)advanceFrame(dt);
        });
        addHierarchyListener(e->{
            if((e.getChangeFlags()&HierarchyEvent.DISPLAYABILITY_CHANGED)!=0&&!isDisplayable()&&!display.switching){
                frames.stop();
                sound.stop();
                SceneCache.clear();
            }
        });
        frames.start();
        name.requestFocusInWindow();
    }

    int frameDelay(boolean active){
        // 已打出的牌需要完成结算和自动保存，即使刚好切到后台或关闭游戏。
        if(combatPlaying()||screen==Screen.RAID&&(raid.opening!=null||raid.aiming&&!reduced))return active?16:20;
        if(!active||reduced&&!busy&&!intro)return SLEEP;
        if(screen==Screen.PLAY)return 16;
        if(intro||chronicle.playing()||pageAge<300)return 20;
        return 33;
    }

    public void openDatabaseSettings() {
        if(screen==Screen.REGISTER || screen==Screen.LOGIN)activate(16);
    }

    // 实际时间转战斗时钟，保留余数，避免 16/17 ms 交替时累积误差。刷新间隔保持不变。
    private long combatRemainder;
    private boolean combatPlaying(){
        return acting||screen==Screen.RAID&&raid.motion!=null;
    }
    void advanceFrame(long dt) {
        if(!reduced&&combatPlaying()){
            long scaled=dt*4+combatRemainder;
            combatRemainder=scaled%5;
            dt=scaled/5;
        }
        tick(dt);
        if(!combatPlaying())combatRemainder=0;
    }

    void tick(long dt) {
        clock+=dt;pageAge+=dt;
        if(screen==Screen.RAID){
            raid.salvage.tick();
            raid.tickMotion(dt*speed);
        }
        cardAngle+=(pointerAngle-cardAngle)*(1-Math.exp(-dt/56.));
        for(int i=0;i<highlights.length;i++){
            double target=focus==i&&!acting?1:0;
            highlights[i]+=(target-highlights[i])*(1-Math.exp(-dt/64.));
            if(Math.abs(highlights[i]-target)<.005)highlights[i]=target;
        }
        if(chronicle.active()){chronicle.tick(dt);repaint();return;}
        if(screen!=Screen.PLAY){repaint();return;}
        long previous=elapsed;
        elapsed+=dt*speed;
        if(intro && elapsed>=1050)intro=false;
        if(acting) {
            if(!reduced && card<2 && previous<137 && elapsed>=137)sound.play(AIR);
            if(elapsed>=265 && step==0) {
                shadowHit=reduced?0:d.shadowFollow(card);
                result=card==3?d.useFood(food):d.play(card,shadowHit);step++;
                sound.play(switch(card){case 0 -> CUT;case 1 -> CRUSH;case 2 -> HEAL;default -> FOOD;});
            }
            int chase=265+Combo.GAP;
            if(shadowHit>0){
                if(previous<chase-100&&elapsed>=chase-100)sound.play(AIR);
                if(previous<chase&&elapsed>=chase){
                    arena.beforeHit(chase);
                    d.followShadow(card,shadowHit);result=shadowHit;sound.play(CUT);
                }
            }
            int at=replyImpact();
            if(!reduced&&previous<at-125&&elapsed>=at-125&&d.enemy.isAlive()&&d.threat()>0)sound.play(AIR);
            if(elapsed>=at&&step==1&&d.enemy.isAlive()){
                doubleReply=!reduced&&d.doubleStrike()&&d.firstStrike()<d.hero.HP;
                if(doubleReply)secondHit=d.threat()-d.firstStrike();
                arena.beforeHit(at);result=d.counter(secondHit);step++;
                if(!reduced)sound.play(result==0?GUARD:!d.special?HURT:switch(d.foe){
                    case 0,7,8 -> CRUSH;case 3,9,Duel.BOSS,Duel.DRAGON -> FIRE;case Duel.QUEEN -> GUARD;default -> HURT;
                });
            }
            int last=at+(doubleReply?Combo.GAP:0);
            if(doubleReply){
                if(previous<last-100&&elapsed>=last-100)sound.play(AIR);
                if(previous<last&&elapsed>=last){
                    arena.beforeHit(last);
                    result=Math.min(secondHit,d.hero.HP);d.hero.takeDamage(secondHit);
                    d.log.add("敌方追击  ·  失去 "+result+" 生命");
                    sound.play(result==0?GUARD:d.foe==7?CRUSH:HURT);
                }
            }
            int end=!d.enemy.isAlive()?at-770+CombatMotion.DEFEAT:last+(!d.hero.isAlive()?CombatMotion.DEFEAT:475);
            if(elapsed>=end) {
                acting=false;
                d.advance();
                if(!d.hero.isAlive()){sound.play(LOSE);showScreen(Screen.LOSE);}
                else if(!d.enemy.isAlive()){sound.play(WIN);showScreen(Screen.WIN);}
                autoSave();
            }
        }
        repaint();
    }

    private double scale() {return Math.min(getWidth()/1440.,getHeight()/810.);}
    private double left() {return (getWidth()-1440*scale())/2;}
    private double top() {return (getHeight()-810*scale())/2;}
    private void point(MouseEvent e) {
        int x=(int)((e.getX()-left())/scale()),y=(int)((e.getY()-top())/scale());
        pointerX=x;pointerY=y;
        int old=focus;
        focus=-1;
        for(var b:buttons.entrySet()) if(b.getValue().contains(x,y))focus=b.getKey();
        if(screen==Screen.ROUTE){
            if(focus==40||focus==41)focus-=5;
            else if(focus==TowerView.THIRD_NODE)focus=TowerView.THIRD;
            if(!chronicle.active()&&tower.phase()==Tower.Phase.MAP)towerView.preview(x,y);
        }
        pointerAngle=focus>=0&&focus<3?(x-Arena.cardX(focus))*.00065:0;
        if(old!=focus && e.getID()==MouseEvent.MOUSE_MOVED)pickSound();
        setCursor(Cursor.getPredefinedCursor(focus==-1?Cursor.DEFAULT_CURSOR:Cursor.HAND_CURSOR));
        repaint();
    }
    private void pickSound() {
        if(focus>=0 && focus<3 && !intro && !acting && clock-lastPick>=85) {
            sound.play(PICK);lastPick=clock;
        }
    }
    void key(int k) {
        if(journeyTarget>=0){
            if(busy)return;
            if(k==KeyEvent.VK_ESCAPE)activate(HomeView.CANCEL);
            else if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_TAB){
                focus=focus==HomeView.CANCEL?HomeView.CONFIRM:HomeView.CANCEL;repaint();
            }else if(k==KeyEvent.VK_ENTER||k==KeyEvent.VK_SPACE)
                activate(focus==HomeView.CONFIRM?HomeView.CONFIRM:HomeView.CANCEL);
            return;
        }
        if(screen==Screen.RAID){raid.key(k);return;}
        if(k==KeyEvent.VK_E&&raidEntry()){activate(RaidView.OPEN);return;}
        towerView.clearPreview();
        if(transfer.active()){transfer.key(k);return;}
        if(chronicle.active()){chronicle.key(k);return;}
        if(k==KeyEvent.VK_M && (screen==Screen.PLAY||screen==Screen.MENU||screen==Screen.OPTIONS)){
            sound.toggleEffects();repaint();return;
        }
        if(acting||busy)return;
        if(intro) {intro=false;repaint();return;}
        if(k==KeyEvent.VK_ESCAPE) {back();return;}
        if(screen==Screen.HOME){
            if((k==KeyEvent.VK_ENTER||k==KeyEvent.VK_SPACE)&&focus<0&&!buttons.isEmpty()){
                activate(buttons.keySet().iterator().next());return;
            }
            if(k==KeyEvent.VK_S){activate(64);return;}
            if(k==KeyEvent.VK_T){activate(HomeView.TRAINING);return;}
            if(k==KeyEvent.VK_C){activate(HomeView.CITY);return;}
            if(k==KeyEvent.VK_I){activate(HomeView.VAULT);return;}
            if(k==KeyEvent.VK_L){activate(HomeView.LIBRARY);return;}
            if(k==KeyEvent.VK_1){activate(11);return;}
            if(k==KeyEvent.VK_2){activate(RaidView.OPEN);return;}
        }
        if(screen==Screen.ROUTE&&tower.phase()==Tower.Phase.MAP){
            if(k==KeyEvent.VK_UP||k==KeyEvent.VK_DOWN){towerView.scroll(k==KeyEvent.VK_UP?1:-1);return;}
            if(k==KeyEvent.VK_HOME||k==KeyEvent.VK_SPACE){towerView.scroll(0);return;}
        }
        if(screen==Screen.JOBS){
            if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_RIGHT){
                activate(HeroSelect.FACE+Math.floorMod(job.ordinal()+(k==KeyEvent.VK_LEFT?-1:1),3));return;
            }
            if(k==KeyEvent.VK_ENTER&&(focus<0||HeroSelect.isFace(focus))){
                activate(43+job.ordinal());return;
            }
        }
        if(k==KeyEvent.VK_T&&(screen==Screen.SAVES||screen==Screen.JOBS)){activate(TransferView.OPEN);return;}
        if(k==KeyEvent.VK_G){activate(CatalogView.OPEN);return;}
        if(screen==Screen.CATALOG){catalog.key(k);return;}
        if(k==KeyEvent.VK_J&&screen==Screen.ROUTE){activate(96);return;}
        if(k==KeyEvent.VK_V){activate(92);return;}
        if(screen==Screen.STYLES&&k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3){activate(93+k-KeyEvent.VK_1);return;}
        if(k==KeyEvent.VK_B&&screen==Screen.ROUTE){activate(80);return;}
        if(k==KeyEvent.VK_4&&screen==Screen.PROFILE){activate(79);return;}
        if(screen==Screen.SHOP&&k>=KeyEvent.VK_1&&k<=KeyEvent.VK_8){activate(81+k-KeyEvent.VK_1);return;}
        if(k==KeyEvent.VK_R){activate(68);return;}
        if(screen==Screen.CAREER){
            if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3){activate(69+k-KeyEvent.VK_1);return;}
            if(k==KeyEvent.VK_PAGE_UP||k==KeyEvent.VK_PAGE_DOWN){activate(k==KeyEvent.VK_PAGE_UP?72:73);return;}
        }
        if(screen==Screen.SAVES){
            if(k==KeyEvent.VK_1||k==KeyEvent.VK_2){activate(59+k-KeyEvent.VK_1);return;}
            if(k==KeyEvent.VK_S){activate(63);return;}
        }
        if(k==KeyEvent.VK_C && (screen==Screen.PLAY||screen==Screen.ROUTE||screen==Screen.PROFILE)){
            activate(42);return;
        }
        if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3&&(screen==Screen.JOBS||screen==Screen.PROFILE)){
            activate((screen==Screen.JOBS?43:46)+k-KeyEvent.VK_1);return;
        }
        if(screen==Screen.ROUTE && k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3){
            int option=k-KeyEvent.VK_1;
            if(tower.phase()==Tower.Phase.MAP)activate(TowerView.actionId(option));
            else if(tower.phase()==Tower.Phase.EVENT&&option<2)activate(37+option);
            else if(option==0)activate(39);
        }
        else if(k==KeyEvent.VK_1 && screen==Screen.REGISTER)activate(7);
        else if(k==KeyEvent.VK_2 && screen==Screen.LOGIN)activate(8);
        else if(k==KeyEvent.VK_3 && (screen==Screen.LOGIN||screen==Screen.REGISTER))activate(26);
        else if(k==KeyEvent.VK_4 && screen==Screen.PLAY)activate(27);
        else if(k>=KeyEvent.VK_1 && k<=KeyEvent.VK_5 && screen==Screen.BAG)activate(30+k-KeyEvent.VK_1);
        else if(k>=KeyEvent.VK_1 && k<=KeyEvent.VK_3 && screen==Screen.PLAY)activate(k-KeyEvent.VK_1);
        else if(k==KeyEvent.VK_ENTER || k==KeyEvent.VK_SPACE) {
            if(focus!=-1)activate(focus);
            else if(screen==Screen.ROUTE && tower.phase()==Tower.Phase.RESULT)activate(39);
            else if(screen==Screen.ROUTE && tower.phase()==Tower.Phase.MAP && tower.routeCount()==1)activate(35);
            else if(screen==Screen.WIN)activate(10);
            else if(screen==Screen.LOSE)activate(11);
        } else if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_TAB||k==KeyEvent.VK_LEFT||k==KeyEvent.VK_DOWN||k==KeyEvent.VK_UP) {
            var ids=new ArrayList<>(buttons.keySet());
            ids.removeIf(id->id==40||id==41||id==TowerView.THIRD_NODE);
            if(ids.isEmpty())return;
            boolean reverse=k==KeyEvent.VK_LEFT||k==KeyEvent.VK_UP;
            int index=ids.indexOf(focus);
            if(screen==Screen.HOME&&index<0)index=0;
            focus=ids.get(index<0?0:Math.floorMod(index+(reverse?-1:1),ids.size()));
            pointerAngle=0;pickSound();
            repaint();
        }
    }
    private void back() {
        if(busy)return;
        if(screen==Screen.HOME)return;
        if(screen==Screen.OPTIONS){showScreen(Screen.HOME);return;}
        if(screen==Screen.CATALOG){catalog.data=null;showScreen(catalogReturn);return;}
        if(screen==Screen.STYLES){showScreen(styleReturn);return;}
        if(screen==Screen.CAREER){showScreen(careerReturn);career.page=null;return;}
        if(screen==Screen.DATABASE){showScreen(returnTo);return;}
        if(screen==Screen.FIND||screen==Screen.PHONE||screen==Screen.RESET){showScreen(Screen.LOGIN);return;}
        if(screen==Screen.BIND){signedIn();return;}
        if(screen==Screen.SAVES){
            if(confirmSave){confirmSave=false;message="";repaint();return;}
            showScreen(saveReturn);return;
        }
        if(screen==Screen.STATS){showScreen(Screen.JOBS);return;}
        if(screen==Screen.PROFILE){showScreen(onRoad()?Screen.ROUTE:Screen.PLAY);return;}
        if(d==null) {
            if(screen==Screen.JOBS)showScreen(Screen.HOME);
            else if(screen==Screen.LOGIN)showScreen(Screen.REGISTER);
            return;
        }
        player=d.hero.name;
        if(screen==Screen.WIN||screen==Screen.LOSE)return;
        if(screen==Screen.PLAY||screen==Screen.ROUTE)showScreen(Screen.MENU);
        else if(screen==Screen.LOGIN||screen==Screen.REGISTER)showScreen(Screen.MENU);
        else if(onRoad())showScreen(Screen.ROUTE);
        else if(screen==Screen.JOBS&&!d.enemy.isAlive())showScreen(Screen.WIN);
        else if(screen==Screen.JOBS&&!d.hero.isAlive())showScreen(Screen.LOSE);
        else showScreen(Screen.PLAY);
    }

    private boolean onRoad(){return tower!=null&&tower.phase()!=Tower.Phase.BATTLE;}

    void showScreen(Screen to) {
        towerView.locate();
        pageAge=0;
        pointerAngle=cardAngle=0;
        sound.battle(to==Screen.PLAY||(to==Screen.MENU||to==Screen.PROFILE||to==Screen.STYLES)&&!onRoad()||to==Screen.HELP||to==Screen.BAG);
        java.util.Arrays.fill(highlights,0);
        screen=to;focus=-1;message="";
        buttons.clear();setCursor(Cursor.getDefaultCursor());
        boolean auth=to==Screen.LOGIN||to==Screen.REGISTER;
        name.setVisible(auth||to==Screen.FIND);
        phone.setVisible(to==Screen.REGISTER||to==Screen.PHONE||to==Screen.BIND);
        phone.setText("");
        if(to!=Screen.RESET)verifiedPhone="";
        pass.setVisible(auth||to==Screen.RESET);
        again.setVisible(to==Screen.REGISTER||to==Screen.RESET);code.setVisible(to==Screen.LOGIN);
        for(JTextField f:new JTextField[]{port,database,dbUser,dbPassword})f.setVisible(to==Screen.DATABASE);
        dbPassword.setText("");
        pass.setText("");again.setText("");code.setText("");
        if(auth) {
            codeText=Login.getCode();
            (to==Screen.LOGIN&&!name.getText().isBlank()?pass:name).requestFocusInWindow();
        } else if(to==Screen.DATABASE)(dbUser.getText().isBlank()?dbUser:dbPassword).requestFocusInWindow();
        else if(to==Screen.FIND)name.requestFocusInWindow();
        else if(phone.isVisible())phone.requestFocusInWindow();
        else if(to==Screen.RESET)pass.requestFocusInWindow();
        else requestFocusInWindow();
        revalidate();repaint();
    }

    private void askJourney(int target,boolean raidLoss){
        journeyTarget=target;droppingRaid=raidLoss;
        buttons.clear();focus=HomeView.CANCEL;message="";repaint();
    }
    boolean confirmRaidEntry(){
        if(journal==null||readFailed)return true;
        if(!journal.climbing())return false;
        askJourney(RaidView.OPEN,false);
        return true;
    }
    private void clearClassic(){
        d=null;tower=null;badgeNotice="";confirmSave=false;
        saveFailure="";saveConflict=false;intro=acting=false;
    }
    private void journeyChoice(int id){
        if(busy)return;
        if(id==HomeView.CANCEL){
            journeyTarget=-1;focus=-1;buttons.clear();message="";repaint();return;
        }
        if(id!=HomeView.CONFIRM)return;
        int target=journeyTarget;
        background(()->{
            if(droppingRaid)journal.abandonRaid();
            else journal.abandonClassic();
            return true;
        },ok->{
            journeyTarget=-1;
            clearClassic();
            showScreen(Screen.HOME);
            if(target==RaidView.OPEN)raid.open(accounts.saves());
            else if(target==11)activate(11);
            else if(target==59||target==60)loadClassic(target==59?Slot.AUTO:Slot.MANUAL);
            else message=droppingRaid?"远征已按阵亡结算":"已放弃本次爬塔";
        });
    }
    void activate(int id) {
        if(journeyTarget>=0){journeyChoice(id);return;}
        if(screen==Screen.RAID){raid.click(id);return;}
        if(id==RaidView.OPEN&&raidEntry()){
            if(!confirmRaidEntry())raid.open(accounts.saves());
            return;
        }
        if(transfer.active()){transfer.choose(id);return;}
        if(chronicle.active()){
            if(!chronicle.playing())chronicle.choose(id);
            return;
        }
        if(acting||intro||busy)return;
        if(id==HomeView.ABANDON&&journal!=null&&!readFailed){
            if(screen==Screen.HOME&&(journal.raiding()||journal.climbing()))
                askJourney(HomeView.RETURN,journal.raiding());
            else if(screen==Screen.MENU&&journal.climbing()&&saveFailure.isEmpty())
                askJourney(HomeView.RETURN,false);
            return;
        }
        if(screen==Screen.HOME){
            if(id==59&&!readFailed&&journal!=null&&journal.raiding()){
                activate(RaidView.OPEN);return;
            }
            if(id==HomeView.TRAINING){raid.openPractice();return;}
            if(id==HomeView.CITY&&journal!=null){raid.openCity(accounts.saves());return;}
            if(id==HomeView.SETTINGS){showScreen(Screen.OPTIONS);return;}
            if((id==HomeView.VAULT||id==HomeView.LIBRARY)&&journal!=null){
                raid.openVault(accounts.saves(),id==HomeView.LIBRARY);return;
            }
            if(id==11&&readFailed){openSaves(screen);return;}
            if(id==11&&journal!=null&&journal.climbing()){
                saveAction(59);return;
            }
        }
        if(id==11&&screen!=Screen.BIND&&journal!=null&&journal.raiding()){
            askJourney(11,true);return;
        }
        if(id==HomeView.RETURN&&(screen==Screen.MENU||screen==Screen.LOSE||screen==Screen.WIN)){
            if(journal==null||!saveFailure.isEmpty())return;
            clearClassic();
            showScreen(Screen.HOME);return;
        }
        if(id==TransferView.OPEN){transfer.open();return;}
        if(id==132&&(panelOffset()!=0||screen==Screen.STATS)){toggleWindow();return;}
        if(screen==Screen.STATS&&id==HeroView.RESET_POINTS){
            java.util.Arrays.fill(points,0);
            focus=-1;repaint();return;
        }
        if(screen==Screen.CATALOG){
            if(id==CatalogView.OPEN||id==CatalogView.EXIT)back();
            else if(id==CatalogView.RELOAD)readCatalog();
            else catalog.choose(id);
            return;
        }
        if(id==CatalogView.OPEN){
            if(journal==null||!canBrowse()&&screen!=Screen.CAREER&&screen!=Screen.PROFILE)return;
            catalogReturn=screen;
            showScreen(Screen.CATALOG);
            catalog.reset();
            readCatalog();
            return;
        }
        if(id==96){chronicle.open();return;}
        if(screen==Screen.ROUTE&&id>=TowerView.UP&&id<=TowerView.DOWN){
            towerView.scroll(TowerView.HOME-id);return;
        }
        if(id>=35&&id<=39||id==TowerView.THIRD){
            if(screen!=Screen.ROUTE)return;
            boolean travel=tower.phase()==Tower.Phase.MAP;
            int option=id==TowerView.THIRD?2:id-35;
            if(travel&&(id<=36||id==TowerView.THIRD)&&option<tower.routeCount()){
                tower.enter(tower.lane(option));
            }else if((id==37||id==38)&&tower.phase()==Tower.Phase.EVENT){
                tower.decide(id-37);
            }else if(id==39&&tower.phase()==Tower.Phase.RESULT){
                tower.fight();
            }else return;
            if(onRoad()){sound.play(travel?PICK:HEAL);showScreen(Screen.ROUTE);}
            else begin();
            autoSave();
            return;
        }
        if(screen==Screen.JOBS&&HeroSelect.isFace(id)){
            job=Loadout.Job.values()[id-HeroSelect.FACE];
            heroView.previewStyle=0;
            sound.play(PICK);focus=-1;buttons.clear();repaint();return;
        }
        if(screen==Screen.JOBS&&(id==HeroSelect.PREV_STYLE||id==HeroSelect.NEXT_STYLE)){
            heroView.previewStyle^=1;
            sound.play(PICK);focus=-1;repaint();return;
        }
        if(id>=78){
            if(id==92){
                if(screen==Screen.STYLES){back();return;}
                if(!onRoad() || (screen!=Screen.ROUTE&&screen!=Screen.PROFILE))return;
                styleReturn=screen;
                showScreen(Screen.STYLES);
            }
            if(id>=93&&id<=95&&screen==Screen.STYLES&&onRoad()){
                var next=id==95?Loadout.Style.BASE:Loadout.Style.of(d.kit.job,id-93);
                if(next==d.kit.style())return;
                tower.attune(next);
                sound.play(DEAL);autoSave();
            }
            if(id==90&&(screen==Screen.MENU||screen==Screen.OPTIONS))toggleWindow();
            if(id==91&&(screen==Screen.MENU||screen==Screen.OPTIONS))speed=speed%3+1;
            if(id==79&&screen==Screen.PROFILE)heroView.tab=heroView.tab==3?0:3;
            if(id==80&&screen==Screen.ROUTE&&new Market(tower).open()){
                receipt="";showScreen(Screen.SHOP);
            }
            if(id>=81&&id<=88&&screen==Screen.SHOP){
                var shop=new Market(tower);
                var offer=shop.offer(id-81);
                if(!offer.blocked().isEmpty())receipt=offer.blocked();
                else{
                    receipt=shop.buy(id-81)+"   /   -"+offer.price()+" 金币";
                    sound.play(PICK);
                    autoSave();
                }
            }
            focus=-1;buttons.clear();repaint();return;
        }
        if(id==77&&screen==Screen.DATABASE){useLocal();return;}
        if(id>=68){careerAction(id==76?68:id);return;}
        if(id>=59){saveAction(id);return;}
        if(id==42){
            if(screen==Screen.PROFILE){back();return;}
            if(screen==Screen.PLAY||screen==Screen.ROUTE){
                heroView.tab=0;showScreen(Screen.PROFILE);
            }
            return;
        }
        if(screen==Screen.JOBS&&id>=43&&id<=45){
            job=Loadout.Job.values()[id-43];
            sound.play(PICK);showScreen(Screen.STATS);return;
        }
        if(screen==Screen.PROFILE&&id>=46&&id<=58){
            if(id<=48)heroView.tab=id-46;
            else if(onRoad()&&(heroView.tab==0||heroView.tab==3)&&id<=54){
                var item=Loadout.Item.values()[id-49+(heroView.tab==3?12:0)];
                if(d.kit.owns(item))tower.equip(item);
            }else if(onRoad()&&heroView.tab==2&&id>=55&&d.kit.unlocked(id-55)){
                tower.selectSkill(id-55);
            }
            if(id>48&&onRoad())autoSave();
            sound.play(PICK);focus=-1;buttons.clear();repaint();return;
        }
        if(id>=0&&id<3 && screen==Screen.PLAY) {
            if(!d.playable(id))return;
            perform(id);return;
        }
        switch(id) {
            case 3 -> showScreen(Screen.HELP);
            case 4 -> showScreen(Screen.MENU);
            case 5 -> back();
            case 6 -> {reduced=!reduced;repaint();}
            case 28 -> {sound.toggleEffects();sound.play(PICK);repaint();}
            case 29 -> {sound.toggleMusic();repaint();}
            case 7 -> {
                if(screen==Screen.MENU||screen==Screen.HOME){tower=null;d=null;journal=null;player="";saveFailure="";}
                showScreen(Screen.LOGIN);
            }
            case 8 -> showScreen(Screen.REGISTER);
            case 9 -> submit();
            case 10 -> {
                if(screen!=Screen.WIN || d.rewardPending())return;
                tower.proceed();showScreen(Screen.ROUTE);autoSave();
                if(tower.floor()==1)chronicle.start(tower.region(),false);
            }
            case 11 -> {
                if(screen==Screen.BIND){signedIn();return;}
                java.util.Arrays.fill(points,0);
                showScreen(Screen.JOBS);
            }
            case 12 -> {
                if(screen!=Screen.STATS||leftover()!=0)return;
                tower=new Tower(player,points,rng,job);
                d=tower.duel;
                if(journal!=null)journal.acceptAuto();
                showScreen(Screen.ROUTE);autoSave();chronicle.start(tower.region(),false);
            }
            case 13 -> {codeText=Login.getCode();code.setText("");code.requestFocusInWindow();repaint();}
            case 14,15 -> {
                if(screen!=Screen.WIN || !d.rewardPending())return;
                d.choose(id==14?Duel.Reward.STRENGTH:Duel.Reward.REST);
                showScreen(Screen.WIN);autoSave();
            }
            case 16 -> {returnTo=screen;showScreen(Screen.DATABASE);}
            case 17 -> configure();
            case 18 -> {createDatabase=!createDatabase;repaint();}
            case 19 -> {remember=!remember;repaint();}
            case 26 -> {
                if(screen!=Screen.LOGIN&&screen!=Screen.REGISTER)return;
                if(!configured()){activate(16);return;}
                showScreen(Screen.FIND);
            }
            case 27 -> {if(screen==Screen.PLAY)showScreen(Screen.BAG);}
            default -> {
                if(screen==Screen.BAG && id>=30 && id<35 && d.hero.HP<d.hero.maxHP && d.countFood(id-30)>0) {
                    food=id-30;
                    showScreen(Screen.PLAY);
                    perform(3);
                }
                if(screen==Screen.STATS&&id>=20&&id<=25) {
                    int i=(id-20)/2;
                    if(id%2==0&&points[i]>0)points[i]--;
                    if(id%2==1&&leftover()>0)points[i]++;
                    repaint();
                }
            }
        }
    }
    private boolean hasSaves(){
        return journal!=null&&(journal.exists(Slot.AUTO)||journal.exists(Slot.MANUAL));
    }
    private void signedIn(){
        badgeNotice="";career.page=null;
        d=null;tower=null;saveFailure="";intro=acting=false;
        var store=accounts.saves();
        journal=store==null?null:new Journal(store,player);
        confirmSave=false;readFailed=journal!=null;
        showScreen(Screen.HOME);
        if(journal!=null)refreshJournal();
    }
    private void openSaves(Screen from){
        saveReturn=from;confirmSave=false;readFailed=true;
        showScreen(Screen.SAVES);
        refreshJournal();
    }
    private void refreshJournal(){
        background(()->{journal.refresh(d==null);return true;},ok->{
            readFailed=false;message="";
        });
    }
    private void readCatalog(){
        catalog.data=null;
        background(journal::catalog,result->{catalog.data=result;message="";});
    }
    private boolean canBrowse(){
        return screen==Screen.HOME||screen==Screen.JOBS||screen==Screen.SAVES&&!confirmSave&&!readFailed||
                screen==Screen.WIN||screen==Screen.LOSE||screen==Screen.MENU||screen==Screen.ROUTE||screen==Screen.PLAY;
    }
    private void careerAction(int id){
        if(journal==null)return;
        if(screen!=Screen.CAREER){
            if(id!=68||!canBrowse())return;
            careerReturn=screen;
            career.tab=career.board=career.history=0;
            showScreen(Screen.CAREER);
        }else if(id==68||id==75){back();return;}
        else if(id>=69&&id<=71){
            career.tab=id-69;focus=-1;buttons.clear();repaint();return;
        }else if(id==72||id==73){
            if(career.page==null||career.tab==1)return;
            int next=career.index()+(id==72?-1:1);
            if(next<0||next>=career.pages())return;
            if(career.tab==0)career.board=next;
            else career.history=next;
        }else if(id==74){career.board=career.history=0;}
        else return;
        career.page=null;
        background(()->journal.career(career.board,career.history),result->{
            career.page=result;message="";
        });
    }
    private void autoSave(){
        if(journal==null||tower==null)return;
        writeSlot(Slot.AUTO);
    }
    private void writeSlot(Slot slot){
        var data=SaveGame.capture(tower);
        saving=true;
        background(()->{journal.write(slot,data);return true;},ok->{
            saving=false;
            var awarded=journal.unlocked();
            badgeNotice=awarded.isEmpty()?"":"成就解锁   ·   "+awarded.get(0).title+
                    (awarded.size()==1?"":"   等 "+awarded.size()+" 项");
            if(slot==Slot.AUTO){saveFailure="";message="";}
            else {confirmSave=false;saveFailure="";message="手动存档已保存";}
        });
    }
    private void saveAction(int id){
        if(journal==null)return;
        if(id==64&&(screen==Screen.HOME||screen==Screen.MENU||screen==Screen.LOSE)){openSaves(screen);return;}
        if(id==67&&!saveFailure.isEmpty()){
            if(saveConflict)openSaves(screen);
            else autoSave();
            return;
        }
        if(screen!=Screen.SAVES&&!(screen==Screen.HOME&&id==59))return;
        if(id==66){back();return;}
        if(id==61){openSaves(saveReturn);return;}
        if(readFailed)return;
        if(id==63&&d!=null&&d.hero.isAlive()){
            if(journal.exists(Slot.MANUAL)&&!confirmSave){
                confirmSave=true;message="再次点击确认，将替换之前的手动档";repaint();
            }else writeSlot(Slot.MANUAL);
            return;
        }
        if(confirmSave)return;
        if(id==62){activate(11);return;}
        if(id!=59&&id!=60)return;
        Slot slot=id==59?Slot.AUTO:Slot.MANUAL;
        var preview=journal.preview(slot);
        if(preview==null||!preview.duel.hero.isAlive())return;
        if(journal.raiding()){askJourney(id,true);return;}
        loadClassic(slot);
    }
    private void loadClassic(Slot slot){
        try{
            tower=journal.load(slot);d=tower.duel;job=d.kit.job;
            badgeNotice="";
            saveFailure="";intro=acting=false;elapsed=1600;step=0;card=0;
            arena.prepareAction();
            showScreen(onRoad()?Screen.ROUTE:d.enemy.isAlive()?Screen.PLAY:Screen.WIN);
            if(slot==Slot.MANUAL)autoSave();
        }catch(java.io.IOException e){message="无法读取该存档，请刷新或选择另一档";repaint();}
    }
    void imported(){if(screen==Screen.JOBS)openSaves(Screen.JOBS);}
    private boolean raidEntry(){
        return journal!=null&&!readFailed&&!busy&&!transfer.active()&&(screen==Screen.HOME||screen==Screen.JOBS||
                screen==Screen.SAVES&&!confirmSave&&!readFailed);
    }
    private void saveStatus(Graphics2D g){
        if((screen==Screen.LOSE||screen==Screen.WIN)&&journal!=null&&!busy&&saveFailure.isEmpty())
            button(g,HomeView.RETURN,137,47,190,"返回主菜单",false,true);
        if(screen==Screen.JOBS)return;
        if(raidEntry())button(g,RaidView.OPEN,399,47,213,"卡牌远征 [E]",true,true);
        if(journal==null||panelOffset()!=0)return;
        if(!busy&&screen==Screen.SAVES&&!confirmSave&&!readFailed)
            nav(g,TransferView.OPEN,166,"book","存档迁移 [T]");
        if(screen==Screen.SAVES&&!busy&&!confirmSave&&!readFailed||
                screen==Screen.WIN||screen==Screen.LOSE)
        {
            nav(g,CatalogView.OPEN,1100,"book","典藏 [G]");
            nav(g,68,1296,"crown","战绩 [R]");
        }
        if(screen==Screen.SAVES)return;
        if(saving){
            rect(g,alpha(NIGHT,.9),585,73,270,39);
            text(g,"正在保存旅途…",720,92,UI,18,GOLD);
        }else if(!saveFailure.isEmpty()){
            rect(g,alpha(NIGHT,.97),300,74,840,51);
            text(g,"未保存  ·  "+saveFailure+(saveConflict?"   [查看存档]":"   [点击重试]"),720,99,UI,19,GOLD);
            buttons.put(67,new Rectangle(300,74,840,51));
        }else if(!badgeNotice.isEmpty()&&(screen==Screen.WIN||screen==Screen.LOSE)){
            Shape band=cut(465,17,510,54,15);
            fill(g,alpha(NIGHT,.96),band);line(g,GOLD,1.5f,band);
            icon(g,"crown",505,44,1.1,GOLD);
            text(g,badgeNotice,737,44,UI,21,GOLD);
            buttons.put(76,new Rectangle(465,17,510,54));
        }
    }
    public void requestClose(JFrame window){
        if(busy||acting){
            Timer timer=new Timer(75,e->requestClose(window));
            timer.setRepeats(false);timer.start();return;
        }
        if(!saveFailure.isEmpty()&&JOptionPane.showConfirmDialog(window,
                "自动存档失败，本次进度可能丢失。仍要退出吗？","存档提醒",
                JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        window.dispose();
        System.exit(0);
    }
    private void perform(int action) {
        arena.prepareAction();
        if(!reduced)sound.play(PLAY);
        shadowHit=secondHit=0;doubleReply=false;
        card=action;focus=-1;elapsed=0;step=0;acting=true;
        if(reduced)tick(1035+CombatMotion.DEFEAT);
        repaint();
    }
    private void begin() {
        arena.prepareAction();showScreen(Screen.PLAY);intro=!reduced&&!d.boss();elapsed=0;
        if(d.boss())chronicle.start(tower.region(),true);
        else sound.play(DEAL);
    }
    int leftover() {return 20-points[0]-points[1]-points[2];}

    // JDBC、口令哈希及本机凭据保护都在后台执行，等待期间锁定表单。
    private <T> void background(Callable<T> task,Consumer<T> complete) {
        boolean useSqlite=screen==Screen.DATABASE?switchingLocal:local;
        busy=true;message=useSqlite?"正在读写本地数据…":"正在连接 MySQL…";
        for(var f:fields)f.setEditable(false);
        repaint();
        new SwingWorker<T,Void>() {
            protected T doInBackground() throws Exception {return task.call();}
            protected void done() {
                busy=false;
                for(var f:fields)f.setEditable(true);
                try { complete.accept(get()); }
                catch(InterruptedException e){Thread.currentThread().interrupt();message="操作已中断";}
                catch(java.util.concurrent.ExecutionException e) {
                    if(saving&&screen!=Screen.SAVES)
                        saveConflict=e.getCause() instanceof java.sql.SQLException ex && "40001".equals(ex.getSQLState());
                    message=e.getCause() instanceof java.sql.SQLException sql ?
                            (useSqlite?SqliteAccounts.error(sql):MySqlAccounts.error(sql))
                        : useSqlite?"无法打开本地数据库，请检查文件和目录权限":"无法读取或保存配置，请重新设置并取消记住密码";
                }
                if(saving){
                    saving=false;
                    if(screen!=Screen.SAVES)saveFailure=message;
                    else confirmSave=false;
                }
                repaint();
            }
        }.execute();
    }

    private void useLocal(){
        switchingLocal=true;
        background(()->{
            var store=new SqliteAccounts(DbSettings.SQLITE);
            DbSettings.chooseLocal(true);
            return store;
        },store->{
            accounts=store;local=true;journal=null;
            showScreen(returnTo);message="已启用本地模式，账号与 MySQL 分开保存";
        });
    }

    private void configure() {
        switchingLocal=false;
        DbSettings cfg;
        try {
            cfg=new DbSettings(Integer.parseInt(port.getText().trim()),database.getText().trim(),dbUser.getText().trim(),"");
        } catch(IllegalArgumentException e) {
            message="请填写端口、MySQL 用户名及库名（字母、数字、下划线）";
            repaint();return;
        }
        String password=new String(dbPassword.getPassword());
        var store=new MySqlAccounts(cfg,password);
        boolean create=createDatabase,save=remember;
        background(()->{
            store.setup(create);
            var saved=cfg.save(DbSettings.FILE,password,save);
            DbSettings.chooseLocal(false);
            return saved;
        },saved->{
            settings=saved;accounts=store;createDatabase=false;local=false;journal=null;
            showScreen(returnTo);message="MySQL 已连接，可注册或登录";
        });
    }

    private boolean configured() {
        return local||accounts!=null || settings!=null&&!settings.protectedPassword().isEmpty();
    }

    void submit() {
        if(busy)return;
        Screen form=screen;
        if(form!=Screen.REGISTER&&form!=Screen.LOGIN&&form!=Screen.FIND&&form!=Screen.PHONE
                &&form!=Screen.RESET&&form!=Screen.BIND)return;
        if(!configured()){activate(16);return;}
        boolean newPassword=form==Screen.REGISTER||form==Screen.RESET;
        String digits=form==Screen.RESET?verifiedPhone:phone.getText();
        String n=name.getText().trim();
        char[] password=pass.getPassword(), confirm=again.getPassword();
        String p=newPassword?new String(password):"";
        message="";
        if(!validator.checkLen(n,3,16)||!validator.checkUsername(n))message="用户名需 3～16 位，只含字母和数字，不能为纯数字";
        else if(phone.isVisible()&&!User.validPhone(digits))message="手机号须为 1 开头的 11 位数字";
        else if(newPassword && (!validator.checkLen(p,3,8)||!validator.checkPassword(p)))message="密码需 3～8 位，须包含字母和数字";
        else if(newPassword && !java.util.Arrays.equals(password,confirm))message="两次密码不一致";
        else if(form==Screen.LOGIN && !code.getText().equals(codeText)){message="验证码有误，请重试";activate(13);}
        else if(form==Screen.LOGIN && mistakes.getOrDefault(n,0)>=3)message="密码错误次数过多，可通过手机号重置密码";
        java.util.Arrays.fill(confirm,'\0');
        if(!message.isEmpty()){java.util.Arrays.fill(password,'\0');repaint();return;}
        background(()->{
            try {
                if(accounts==null&&local)accounts=new SqliteAccounts(DbSettings.SQLITE);
                if(accounts==null) {
                    var store=settings.reopen();
                    store.setup(false);
                    accounts=store;
                }
                return switch(form) {
                    case REGISTER -> accounts.register(n,password,digits);
                    case FIND -> accounts.lookup(n);
                    case PHONE -> accounts.verifyPhone(n,digits);
                    case RESET -> accounts.reset(n,digits,password);
                    case BIND -> accounts.bind(n,digits);
                    default -> accounts.login(n,password);
                };
            } finally {java.util.Arrays.fill(password,'\0');}
        },result->{
            switch(result) {
                case REGISTERED -> {showScreen(Screen.LOGIN);message="注册成功，请登录";}
                case DUPLICATE -> message="用户名已注册";
                case UNKNOWN -> message="当前用户名未注册";
                case FOUND -> showScreen(Screen.PHONE);
                case NO_PHONE -> message="尚未绑定手机号，请先使用原密码登录补绑";
                case NEED_BIND -> {mistakes.remove(n);player=n;showScreen(Screen.BIND);}
                case PHONE_OK -> {verifiedPhone=digits;showScreen(Screen.RESET);}
                case WRONG_PHONE -> {
                    if(form==Screen.RESET)showScreen(Screen.PHONE);
                    message="手机号与注册信息不匹配";
                }
                case RESET -> {mistakes.remove(n);showScreen(Screen.LOGIN);message="密码已修改，请使用新密码登录";}
                case DISABLED -> message="该账号已禁用";
                case WRONG_PASSWORD -> {
                    if(form==Screen.BIND){showScreen(Screen.LOGIN);message="请重新登录";break;}
                    int left=3-mistakes.merge(n,1,Integer::sum);
                    message=left==0?"本次运行期间该账号已禁用":"密码错误，还可尝试 "+left+" 次";
                    activate(13);
                }
                case SUCCESS -> {mistakes.remove(n);player=n;signedIn();}
            }
        });
    }

    // Swing 输入控件和绘制的金边表单共用行坐标。
    private int fieldY(int row){
        return switch(screen){
            case DATABASE -> 270+59*row;
            case REGISTER -> 250+64*row;
            case FIND,PHONE,BIND,RESET -> 352+66*row;
            default -> 275+78*row;
        };
    }
    @Override public void doLayout() {
        int row=0;
        for(JTextField f:fields) if(f.isVisible()) {
            double s=Math.max(.05,scale());
            int y=fieldY(row)-23;
            f.setBounds((int)(left()+(625+panelOffset())*s),(int)(top()+y*s),(int)((f==code?145:313)*s),(int)(46*s));
            f.setFont(font(UI,(int)(21*s))); row++;
        }
    }

    @Override protected void paintComponent(Graphics base) {
        super.paintComponent(base);
        Graphics2D g=(Graphics2D)base.create();
        g.translate(left(),top());g.scale(scale(),scale());g.clipRect(0,0,1440,810);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        buttons.clear();
        if(journeyTarget>=0){
            HomeView.confirmJourney(g,this,droppingRaid,journeyTarget);g.dispose();return;
        }
        if(screen==Screen.HOME||screen==Screen.OPTIONS){HomeView.draw(g,this);g.dispose();return;}
        if(screen==Screen.RAID){raid.paint(g);g.dispose();return;}
        if(transfer.active()){transfer.draw(g);g.dispose();return;}
        if(chronicle.active()){chronicle.draw(g);g.dispose();return;}
        if(screen==Screen.STYLES){StyleView.draw(g,this,onRoad());saveStatus(g);g.dispose();return;}
        if(screen==Screen.SHOP){MarketView.draw(g,this);saveStatus(g);g.dispose();return;}
        if(screen==Screen.CATALOG){catalog.draw(g);g.dispose();return;}
        if(screen==Screen.CAREER){career.draw(g);g.dispose();return;}
        if(screen==Screen.STATS){
            heroView.allocation(g,hasSaves());
            fullscreenControl(g,1260,57);
            g.dispose();return;
        }
        if(screen==Screen.JOBS||screen==Screen.PROFILE||screen==Screen.SAVES){
            if(screen==Screen.SAVES)heroView.saves(g);
            else if(screen==Screen.JOBS)heroView.jobs(g);
            else heroView.profile(g,onRoad());
            saveStatus(g);
            g.dispose();return;
        }
        if(screen==Screen.ROUTE || (screen==Screen.MENU && onRoad())){
            towerView.draw(g);
            if(screen==Screen.ROUTE){saveStatus(g);g.dispose();return;}
        } else if(panelOffset()!=0) {
            drawWelcome(g);
            g.translate(panelOffset(),0);
            g.setComposite(AlphaComposite.SrcOver.derive((float)reveal()));
            overlay(g);
        } else {
            arena.draw(g);
        }
        if(screen!=Screen.PLAY && panelOffset()==0) {
            buttons.clear();
            g.setComposite(AlphaComposite.SrcOver.derive((float)reveal()));
            overlay(g);
        }
        saveStatus(g);
        g.dispose();
    }
    @Override protected void paintChildren(Graphics base) {
        Graphics2D g=(Graphics2D)base.create();
        if(panelOffset()!=0)g.setComposite(AlphaComposite.SrcOver.derive((float)reveal()));
        super.paintChildren(g);
        g.dispose();
    }

    void nav(Graphics2D g,int id,int x,String icon,String label) {
        nav(g,id,x,43,icon,label);
    }
    void nav(Graphics2D g,int id,int x,int y,String icon,String label) {
        int width=label.length()*20+66;
        if(!acting)buttons.put(id,new Rectangle(x-width/2,y-26,width,52));
        Color col=focus==id?Color.WHITE:BONE;
        icon(g,icon,x-width/2+26,y,.98,focus==id?BONE:GOLD);
        text(g,label,x+19,y-1,UI,20,col);
    }

    void button(Graphics2D g,int id,int x,int y,int w,String label,boolean primary,boolean enabled) {
        if(enabled)buttons.put(id,new Rectangle(x+panelOffset()-w/2,y-25,w,50));
        Skin.button(g,label,x,y,w,primary,enabled,enabled?hot(id):0);
    }
    private void choice(Graphics2D g,int id,int y,String label) {button(g,id,720,y,348,label,false,true);}
    private void note(Graphics2D g,int y,String msg) {text(g,msg,720,y,UI,19,BONE);}

    private int panelOffset() {
        return switch(screen) {
            case REGISTER,LOGIN,DATABASE,FIND,PHONE,RESET,BIND -> 366;
            default -> 0;
        };
    }

    private void drawWelcome(Graphics2D g) {
        heroView.backdrop(g);
        WelcomeView.draw(g,arena.art.dusk,reduced?0:clock);
        fullscreenControl(g,1280,28);
    }

    private void fullscreenControl(Graphics2D g,int x,int y){
        if(!busy)buttons.put(132,new Rectangle(x-97,y-24,194,47));
        text(g,fullscreen()?"退出全屏  [F11]":"全屏  [F11]",x,y,UI,18,focus==132?Color.WHITE:Skin.SAND);
    }

    private void field(Graphics2D g,JTextField input,String label,int row) {
        Skin.field(g,label,fieldY(row),input.hasFocus(),input==code);
        input.getAccessibleContext().setAccessibleName(label);
    }

    private void rewardChoice(Graphics2D g,int id,int x,boolean rest) {
        double lift=hot(id);
        buttons.put(id,new Rectangle(x-141,300,282,277));
        g=(Graphics2D)g.create();
        if(!reduced)g.translate(0,-8*lift);
        Color accent=rest?Arena.TINT[2]:GOLD;
        Shape frame=cut(x-141,308,282,269,16);
        if(lift>.01)glow(g,x,409,217,alpha(accent,.36*lift));
        fill(g,grad(308,rest?c(0x1c403b):c(0x562d27),269,NIGHT),frame);
        Shape clip=g.getClip();g.clip(frame);
        g.drawImage(arena.art.rewards[rest?1:0],x-141,308,282,139,null);
        rect(g,grad(308,alpha(NIGHT,.18),128,c(0x16151d)),x-141,308,282,139);
        g.setClip(clip);
        line(g,lift>.3?BONE:accent,(float)(1.4+lift*1.8),frame);
        line(g,alpha(accent,.45),1,cut(x-135,314,270,257,12));
        text(g,rest?"休息":"属性增强",x,422,KAI,34,BONE);
        Skin.ornament(g,x,453,119);
        text(g,rest?"恢复最大生命值的 30%":"生命上限 +30",x,490,UI,19,BONE);
        text(g,rest?"本次恢复 "+d.restAmount()+" 点生命":"攻击 +5     防御 +3",x,531,UI,20,accent);
        g.dispose();
    }

    private void foodRow(Graphics2D g,int i,int count,int y,boolean full) {
        if(!full)buttons.put(30+i,new Rectangle(462,y-26,516,52));
        double h=hot(30+i);
        Shape row=cut(462,y-26,516,52,9);
        fill(g,alpha(GOLD,.055+.13*h),row);
        line(g,alpha(GOLD,.13+.74*h),1,row);
        text(g,""+(i+1),490,y-1,NUM,21,GOLD);
        int r=29+(reduced?0:(int)(4*h));
        g.drawImage(arena.art.items[i],554-r,y-r,2*r,2*r,null);
        text(g,Duel.FOODS.get(i),659,y,KAI,24,BONE);
        text(g,"× "+count,770,y,NUM,20,Skin.SAND);
        icon(g,"heart",846,y,.7,full?DULL:Arena.TINT[1]);
        text(g,"+"+((i+1)*10+d.foodBonus()),901,y,NUM,23,full?DULL:Arena.TINT[2]);
        if(h>.01)gem(g,959,y,5,alpha(GOLD,h));
    }

    private String loot() {
        return "金币 +"+d.bounty()+"     蓝量 +"+d.manaRestored+"   ("+d.hero.mp+" / "+d.hero.maxMP+")"
                +(d.drop==null?"":"      获得道具 · "+d.drop.getName());
    }

    private void overlay(Graphics2D g) {
        if(panelOffset()==0)Skin.panel(g,reveal());
        String title=switch(screen) {
            case WIN -> d.rewardPending()?"胜利奖励":d.boss()?"章节完成":"战斗胜利";
            case LOSE -> "旅途终结";
            case MENU -> "游戏菜单";
            case HELP -> "战斗说明";
            case LOGIN -> "旅人登录";
            case REGISTER -> "注册账号";
            case FIND -> "忘记密码";
            case PHONE -> "验证手机号";
            case RESET -> "重置密码";
            case BIND -> "补绑手机号";
            case BAG -> "随身背包";
            case DATABASE -> "数据设置";
            default -> "";
        };
        Skin.heading(g,title,174+(int)(10*(1-reveal())),reveal());
        Skin.ornament(g,720,213,164);
        if(busy) {
            double p=reduced?0:clock/280.;
            for(int i=0;i<3;i++)gem(g,700+i*20,700,4,alpha(GOLD,.6+.4*Math.sin(p-i)));
        }
        switch(screen) {
            case MENU -> {
                button(g,5,720,273,355,onRoad()?"继续旅途":"继续战斗",true,true);
                button(g,64,588,341,234,"存档  /  读档",false,journal!=null);
                button(g,68,852,341,234,"旅人战绩  [R]",false,journal!=null);
                if(journal==null){
                    button(g,11,588,410,234,"重新开局",false,true);
                    button(g,7,852,410,234,"切换账号",false,true);
                }else{
                    button(g,11,551,410,160,"重新开局",false,true);
                    button(g,HomeView.ABANDON,720,410,160,"放弃旅途",false,!busy&&!readFailed&&saveFailure.isEmpty());
                    button(g,HomeView.RETURN,889,410,160,"返回主菜单",false,saveFailure.isEmpty());
                }
                button(g,CatalogView.OPEN,588,476,234,"旅人典藏  [G]",false,journal!=null);
                button(g,6,852,476,234,"减弱动画    "+(reduced?"开":"关"),false,true);
                button(g,28,588,543,234,"音效  [M]    "+(sound.effects?"开":"关"),false,!sound.unavailable);
                button(g,29,852,543,234,"战斗音乐    "+(sound.musicOn?"开":"关"),false,!sound.unavailable);
                button(g,90,588,609,234,(fullscreen()?"窗口":"全屏")+"  [F11]",false,true);
                button(g,91,852,609,234,"战斗速度   ×"+speed,false,true);
                note(g,662,saveFailure.isEmpty()?"每回合自动保存，手动档独立保留":"自动存档失败，请先重试或手动保存");
            }
            case HELP -> {
                note(g,276,"2 "+d.kit.selected(1).title+"  ·  "+d.kit.selected(1).description);
                note(g,318,"3 "+d.kit.selected(2).title+"  ·  "+d.kit.selected(2).description);
                note(g,360,"1 普攻无消耗，2 和 3 各消耗 10 生命与 10 蓝量。");
                note(g,402,"每胜一场恢复 30% 最大蓝量，另有 30% 概率掉落食物。");
                note(g,444,"按 4 打开背包，吃掉一份食物后轮到敌人行动。");
                note(g,486,"每赢 3 场，可选属性增强或恢复最大生命值的 30%。");
                note(g,528,d.elite()?d.enemy.name+"   ·   "+Duel.rule(d.foe):d.boss()?Chapter.fromBoss(d.foe).rule:"每十层挑战首领，按 G 查阅旅人典藏。");
                choice(g,5,613,"返回战斗");
            }
            case BAG -> {
                note(g,266,"生命 "+d.hero.HP+" / "+d.hero.maxHP+"      ·      共 "+d.hero.packageList.size()+" 份");
                if(d.hero.packageList.isEmpty()) {
                    glow(g,720,382,133,alpha(GOLD,.19));
                    g.drawImage(arena.art.items[5],644,300,152,152,null);
                    text(g,"背包为空",720,481,KAI,33,GOLD);
                    note(g,533,"每次击败敌人有 30% 的机会获得一份食物");
                } else {
                    boolean full=d.hero.HP==d.hero.maxHP;
                    int y=322;
                    for(int i=0;i<Duel.FOODS.size();i++)if(d.countFood(i)==0)y+=28;
                    for(int i=0;i<Duel.FOODS.size();i++) {
                        int count=d.countFood(i);
                        if(count==0)continue;
                        foodRow(g,i,count,y,full);
                        y+=56;
                    }
                    note(g,599,full?"生命已满，无需使用道具":"选择一份食物，使用后轮到敌人行动");
                }
                choice(g,5,646,"返回战斗");
            }
            case WIN, LOSE -> {
                boolean win=screen==Screen.WIN;
                if(win && d.rewardPending()) {
                    note(g,265,"累计 "+d.wins+" 胜     ·     当前生命 "+d.hero.HP+" / "+d.hero.maxHP);
                    rewardChoice(g,14,564,false);
                    rewardChoice(g,15,876,true);
                    note(g,610,"只能选择一项，增强属性不会恢复当前生命");
                    text(g,loot(),720,649,UI,18,Arena.TINT[0]);
                    break;
                }
                if(win)heroView.loot(g,d);
                else icon(g,"shield",720,282,2.45*reveal()+.06,GOLD);
                note(g,348,win?"击败"+d.enemy.name+"    ·    当前生命 "+d.hero.HP+" / "+d.hero.maxHP:"你倒在了"+d.enemy.name+"面前");
                text(g,win?loot():"「"+d.taunt+"」",720,397,UI,21,win?Arena.TINT[0]:Arena.TINT[1]);
                text(g,"累计胜场   "+d.wins,720,450,KAI,32,GOLD);
                if(win)note(g,495,d.rewardStatus());
                if(win)button(g,10,720,558,338,d.boss()?"前往"+tower.upcoming().title:"返回爬塔地图",true,true);
                choice(g,11,win?626:568,"重新配点并开局");
                if(!win)button(g,64,720,638,348,"读取存档",false,journal!=null);
            }
            case DATABASE -> {
                String[] labels={"本机端口","数据库名","数据库用户","数据库密码"};
                for(int i=0;i<labels.length;i++)field(g,fields[5+i],labels[i],i);
                button(g,18,604,520,218,createDatabase?"缺库时创建   开":"缺库时创建   关",false,!busy);
                button(g,19,836,520,218,remember?"记住密码   开":"记住密码   关",false,!busy);
                text(g,message.isEmpty()?"MySQL 与本地模式的账号和存档相互独立":message,720,575,UI,18,GOLD);
                button(g,5,582,635,174,"返回",false,!busy);
                button(g,17,823,635,244,"连接 MySQL",true,!busy);
                button(g,77,720,696,450,"使用本地模式  ·  免安装",false,!busy);
            }
            case FIND, PHONE, RESET, BIND -> {
                boolean bind=screen==Screen.BIND;
                String stepTitle=switch(screen) {
                    case FIND -> "第一步    输入要找回的游戏账号";
                    case PHONE -> "第二步    输入注册时填写的手机号";
                    case RESET -> "第三步    输入并确认新密码";
                    default -> "旧账号尚未绑定手机号，可在此补绑";
                };
                note(g,277,stepTitle);
                field(g,screen==Screen.FIND?name:screen==Screen.RESET?pass:phone,
                        screen==Screen.FIND?"用户名":screen==Screen.RESET?"新密码":"手机号",0);
                if(screen==Screen.RESET)field(g,again,"确认密码",1);
                String hint=screen==Screen.RESET?"密码须为 3～8 位字母和数字组合":screen==Screen.FIND?"":"手机号须为 1 开头的 11 位数字";
                text(g,message.isEmpty()?hint:message,720,483,UI,18,GOLD);
                button(g,9,720,546,320,bind?"绑定并继续":screen==Screen.RESET?"修改密码":"下一步",true,!busy);
                button(g,5,720,615,320,bind?"暂时跳过":"返回登录",false,!busy);
            }
            case LOGIN, REGISTER -> {
                boolean login=screen==Screen.LOGIN;
                if(login) {
                    field(g,name,"用户名",0);field(g,pass,"密码",1);
                    field(g,code,"验证码",2);
                    if(!busy)buttons.put(13,new Rectangle(panelOffset()+787,fieldY(2)-24,158,48));
                    WelcomeView.captcha(g,codeText,fieldY(2),hot(13),!busy);
                } else {
                    field(g,name,"用户名",0);field(g,phone,"手机号",1);
                    field(g,pass,"密码",2);field(g,again,"确认密码",3);
                }
                String hint=login?"验证码区分大小写，点击验证码可刷新":"用户名 3～16 位，密码由 3～8 位字母和数字组成";
                if(!configured())hint="首次使用，请先连接本机 MySQL";
                text(g,message.isEmpty()?hint:message,720,497,UI,17,message.isEmpty()?Skin.SAND:GOLD);
                button(g,9,720,565,452,!configured()?"配置 MySQL":login?"登  录":"注  册",true,!busy);
                if(d!=null)button(g,5,545,636,100,"返回",false,!busy);
                button(g,login?8:7,d==null?604:706,636,d==null?218:194,login?"注册新账号":"已有账号登录",false,!busy);
                button(g,26,d==null?836:881,636,d==null?218:128,"忘记密码",false,!busy);
                if(!busy)buttons.put(16,new Rectangle(panelOffset()+557,675,326,43));
                icon(g,"gear",611,697,.7,focus==16?GOLD:DULL);
                text(g,local?"本地模式   ·   数据设置":"MySQL   ·   数据设置",738,696,UI,17,focus==16?BONE:Skin.SAND);
            }
            default -> {}
        }
    }
}
