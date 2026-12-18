package com.it.zuiwen.ui;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

/** 原画是图集，按各个角色的轮廓间隙取图。 */
final class Art {
    final BufferedImage sky = read("terrace25"), dusk;
    final BufferedImage[] items = new BufferedImage[6];
    final BufferedImage climb=read("climb"),vellum=read("raid-vellum");
    final BufferedImage oracle=read("raid-oracle");
    final BufferedImage harbor=read("harbor-home");
    final BufferedImage[] events=new BufferedImage[6];
    final BufferedImage[] bodies = new BufferedImage[15];
    final MonsterMotion[] monsters=new MonsterMotion[Duel.DRAGON+1];
    final HeroMotion[] attacks=new HeroMotion[3];
    final BufferedImage[] rewards = new BufferedImage[2];
    final BufferedImage[] windup=new BufferedImage[bodies.length],attack=new BufferedImage[15],
            hurt=new BufferedImage[15],flash=new BufferedImage[15];
    final BufferedImage[] treasures=new BufferedImage[18];
    final BufferedImage[] relics=new BufferedImage[8],talents=new BufferedImage[3],collectibles=new BufferedImage[21];
    private final java.util.Map<String,BufferedImage> provisions;
    BufferedImage loot(RaidItem item){
        if(item.relic())return relics[item.code];
        if(item.kind.equals("treasure")&&item.code>0&&item.code<=collectibles.length)
            return collectibles[item.code-1];
        return provisions.getOrDefault(item.kind,seal);
    }
    private static BufferedImage[] lootSheet(int id,int n){
        var sheet=read("cel-loot-"+id);
        // 两张原画带浅色雾底，用透明度分离，保留角色同色的白瓷高光。
        matte(sheet,id==0||id==2?166:32,241);
        var tiles=new BufferedImage[n*n];
        int w=sheet.getWidth()/n;
        for(int i=0;i<tiles.length;i++){
            int x=i%n*w,y=i/n*w;
            // 契约的左边卷角越过标准分格。
            if(id==0&&(i==5||i==6))x-=11;
            int left=w,right=0,top=w,bottom=0;
            for(int a=0;a<w;a++)for(int b=0;b<w;b++){
                if((sheet.getRGB(x+a,y+b)>>>24)<96)continue;
                left=Math.min(left,a);right=Math.max(right,a);
                top=Math.min(top,b);bottom=Math.max(bottom,b);
            }
            int side=Math.max(right-left,bottom-top)+10;
            var tile=pose(sheet.getSubimage(x,y,w,w),(left+right-side)/2,(top+bottom-side)/2,side,side);
            tiles[i]=sample(tile,192,192);
        }
        return tiles;
    }
    private final BufferedImage[] portraits=new BufferedImage[3],smallPortraits=new BufferedImage[3];
    final BufferedImage[] avatars=new BufferedImage[3],thumbnails=new BufferedImage[3];
    final BufferedImage[] selection={read("choose-gpt"),read("choose-claude"),read("choose-gemini")};
    final BufferedImage[] selectFaces=new BufferedImage[3];

    // 每个职业保留原有的打击、招牌技和恢复图。新九宫格按防御、两组 C～S 技能排列。
    private final BufferedImage[] strikes=new BufferedImage[3],signature=new BufferedImage[3],recovery=new BufferedImage[3];
    private final BufferedImage[][] forms=new BufferedImage[3][9];
    private final BufferedImage[][] techniques=new BufferedImage[3][9];
    private final java.util.Map<BufferedImage,BufferedImage> miniatures=new java.util.IdentityHashMap<>();
    private final BufferedImage[] classic=new BufferedImage[Loadout.Skill.values().length];

    BufferedImage raidCard(int code,int job){
        int id=code%100;
        if(id==0)return strikes[job];
        if(id==1)return techniques[job][0];
        if(id==29)return omens[2];
        if(id>=33)return forms[Forms.job(id)][Forms.tile(id)];
        if(id>=30)return signature[id-30];
        int owner=RaidCards.job(id);
        return id>=26?recovery[owner]:techniques[owner][1+(id-2)%8];
    }
    BufferedImage ability(Loadout.Skill skill){
        return classic[skill.ordinal()];
    }
    BufferedImage smallCard(int code,int job){
        var image=raidCard(code,job);
        return miniatures.getOrDefault(image,image);
    }
    private BufferedImage classicArt(Loadout.Skill skill){
        // 经典模式卡窗更宽，取景时保留原比例。
        var image=switch(skill){
            case CRUSH -> signature[0];
            case DRAIN,RALLY -> recovery[0];
            case AMBUSH -> signature[1];
            case SIPHON -> recovery[1];
            case ICE -> signature[2];
            case SPRING -> recovery[2];
            case REND -> raidCard(2,0);
            case ROAR -> raidCard(5,0);
            case KEEP -> raidCard(6,0);
            case BASH,AEGIS -> raidCard(7,0);
            case VENOM -> raidCard(10,1);
            case MIASMA -> raidCard(13,1);
            case RAVEN -> raidCard(14,1);
            case REAP -> raidCard(15,1);
            case FINISH -> raidCard(16,1);
            case VEIL -> raidCard(17,1);
            case COMET -> raidCard(19,2);
            case EMBER -> raidCard(20,2);
            case PHOENIX -> raidCard(21,2);
            case SHARD -> raidCard(22,2);
            case BLIZZARD -> raidCard(23,2);
            case FLUX -> raidCard(25,2);
        };
        int height=image.getWidth()*11/20;
        return height>=image.getHeight()?image:image.getSubimage(0,(image.getHeight()-height)/2,image.getWidth(),height);
    }
    BufferedImage hand(Loadout kit,int i){
        return i==0?strikes[kit.job.ordinal()]:ability(kit.selected(i));
    }

    final BufferedImage market=read("fox");
    final BufferedImage[] wares=new BufferedImage[9];
    BufferedImage chest,searchRoom,dojo;
    final BufferedImage[] searchProps=new BufferedImage[6];
    final BufferedImage seal=sealIcon();
    // 余辉印使用独立的金边朱印，图鉴与夜市共用。
    private static BufferedImage sealIcon(){
        var icon=new BufferedImage(240,240,BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=icon.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(120,120);g.rotate(-.17);
        var shade=Ink.c(0x311226);
        for(int i=0;i<16;i++){
            var petal=Ink.poly(-16,-74,0,i%2==0?-111:-96,16,-74,0,-59);
            Ink.line(g,shade,7,petal);
            Ink.fill(g,Ink.grad(-107,Ink.BONE,38,Ink.c(0xdc6819)),petal);
            Ink.gem(g,0,-83,6,Ink.c(0xfff69b));
            g.rotate(Math.PI/8);
        }
        for(int r:new int[]{81,67}){
            var ring=new java.awt.geom.Ellipse2D.Double(-r,-r,2*r,2*r);
            Ink.fill(g,Ink.grad(-r,Ink.c(0xe13720),2*r,Ink.c(0x480b1d)),ring);
            Ink.line(g,shade,r==81?14:7,ring);
            Ink.line(g,Ink.grad(-r,Ink.BONE,2*r,Ink.c(0xf69f2d)),r==81?9:3,ring);
        }
        Ink.text(g,"辉",0,1,Ink.KAI,92,Ink.c(0xffdd83));
        g.dispose();return icon;
    }
    final BufferedImage[] maps={climb,null,null},stages={read("stage-bell"),read("stage-frost"),read("stage-night")},omens=new BufferedImage[3];
    final BufferedImage[] atlas=new BufferedImage[3],mapBosses=new BufferedImage[3];
    Art(){this(read(WelcomeView.COVER));}
    Art(BufferedImage welcome) {
        dusk=Objects.requireNonNull(welcome);
        var scenes=read("portents");
        var charts=read("atlas");
        for(int i=0;i<3;i++){
            int strip=charts.getHeight()/3;
            atlas[i]=charts.getSubimage(0,i*strip+3,charts.getWidth(),strip-6);
            int h=scenes.getHeight()/3;
            omens[i]=scenes.getSubimage(0,i*h+4,scenes.getWidth(),h-8);
            if(i==0)continue;
            var land=read(i==1?"frostcourt":"eclipse");
            int half=land.getHeight()/2;
            maps[i]=land.getSubimage(0,0,land.getWidth(),half-2);
        }
        var goods=read("goods");
        // 图集带有半透明雾底。收紧透明度范围，避免缩放后在深色背景上露出方框。
        for(int y=0;y<goods.getHeight();y++)for(int x=0;x<goods.getWidth();x++){
            int rgba=goods.getRGB(x,y);
            int opacity=Math.min(255,Math.max(0,((rgba>>>24)-185)*5));
            goods.setRGB(x,y,(rgba&0xffffff)|(opacity<<24));
        }
        for(int i=0;i<9;i++){
            int w=goods.getWidth()/3,h=goods.getHeight()/3;
            wares[i]=sample(goods.getSubimage(i%3*w,i/3*h,w,h),128,128);
        }
        searchRoom=read("search-room");
        dojo=read("stage-dojo");
        var props=read("search-props");
        int pw=props.getWidth()/3,ph=props.getHeight()/2;
        for(int i=0;i<searchProps.length;i++)
            searchProps[i]=sample(props.getSubimage(i%3*pw,i/3*ph,pw,ph),320,320);
        chest=searchProps[5];
        loadPortrait(Loadout.Job.WARRIOR,"gpt-warrior",318,113,480);
        loadPortrait(Loadout.Job.ROGUE,"claude-rogue",237,12,550);
        loadPortrait(Loadout.Job.MAGE,"gemini-mage",251,65,488);
        var relicSheet=lootSheet(0,4);
        var finds=lootSheet(1,4);
        var jewelry=lootSheet(2,4);
        var gear=lootSheet(3,3);
        System.arraycopy(relicSheet,0,relics,0,8);
        System.arraycopy(relicSheet,9,talents,0,3);
        System.arraycopy(finds,0,collectibles,0,16);
        System.arraycopy(jewelry,0,collectibles,16,5);
        System.arraycopy(jewelry,8,treasures,0,8);
        treasures[8]=gear[0]; treasures[9]=gear[1];
        treasures[10]=relics[4]; treasures[11]=gear[2];
        System.arraycopy(gear,3,treasures,12,6);
        System.arraycopy(treasures,12,wares,0,6);
        wares[6]=jewelry[6];
        provisions=java.util.Map.of("relicSeal",relicSheet[8],"key",relicSheet[12],
                "pack",relicSheet[13],"seal",relicSheet[14],"exit",relicSheet[15],
                "mystery",jewelry[5],"potion",jewelry[6],"charm",jewelry[7],
                "sword",treasures[0],"armor",treasures[2]);
        BufferedImage sheet=read("events");
        for(int i=0;i<6;i++)events[i]=sheet.getSubimage(512*(i%3)+4,512*(i/3)+4,504,504);
        BufferedImage icons=read("provisions");
        for(int i=0;i<items.length;i++){
            BufferedImage tile=icons.getSubimage(i%3*512,i/3*512,512,512);
            items[i]=sample(sample(tile,256,256),128,128);
        }
        var ink=read("arcana25");
        for(int i=0;i<rewards.length;i++)
            rewards[i]=sample(ink.getSubimage((i+1)*512+5,12,502,316),360,226);
        loadCards("gpt",0);
        loadCards("claude",1);
        loadCards("gemini",2);
        for(var skill:Loadout.Skill.values())classic[skill.ordinal()]=classicArt(skill);
        // 龙娘突刺时剑尖越过图集中线，按剑尖和相邻龙尾之间的空隙分帧。
        var warrior=read("gpt-warrior");
        matte(warrior,8,249);
        bodies[0]=pose(warrior,4,0,576,618);
        windup[0]=pose(warrior,646,0,576,618);
        attack[0]=pose(warrior,0,628,694,604,0,628,694,628,694,820,650,870,650,1232,0,1232);
        hurt[0]=pose(warrior,665,628,576,606,700,628,1241,628,1241,1234,665,1234,665,870,700,820);
        // Claude 的四个姿势按脚底对齐，出手时保留向右伸出的手牌。
        var rogue=read("claude-rogue");
        matte(rogue,8,249);
        bodies[6]=pose(rogue,126,4,360,594);
        windup[6]=pose(rogue,720,4,360,594);
        attack[6]=pose(rogue,12,633,590,594);
        hurt[6]=pose(rogue,740,633,360,594);
        // 法师的四格以王座为锚点，施法时座椅保持原位。
        var mage=read("gemini-mage");
        matte(mage,8,249);
        bodies[7]=pose(mage,0,0,627,627);
        windup[7]=pose(mage,627,0,627,627);
        attack[7]=pose(mage,0,627,627,627);
        hurt[7]=pose(mage,627,627,627,627);
        attacks[0]=new HeroMotion(0,read("gpt-warrior-attack"),read("gpt-warrior-flow"),hurt[0]);
        attacks[1]=new HeroMotion(1,read("claude-rogue-attack"),read("claude-rogue-flow"),hurt[6]);
        attacks[2]=new HeroMotion(2,read("gemini-mage-attack"),read("gemini-mage-flow"),hurt[7]);
        // 实战、图鉴、战绩和地图首领共用同一套姿势。
        for(int i=0;i<monsters.length;i++){
            var sheetFrames=read("monster-"+i);
            matte(sheetFrames,24,240);
            var motion=new MonsterMotion(i,sheetFrames,i==7?read("shadow-idle"):null);
            monsters[i]=motion;
            int id=Duel.sprite(i);
            bodies[id]=motion.idle();
            windup[id]=motion.ready();
            attack[id]=motion.strike();
            hurt[id]=motion.hurt();
        }
        for(Chapter chapter:Chapter.values()){
            var sprite=bodies[Duel.sprite(chapter.boss)];
            int h=chapter==Chapter.NIGHT?99:135,w=h*sprite.getWidth()/sprite.getHeight();
            mapBosses[chapter.ordinal()]=sample(sample(sprite,w*2,h*2),w,h);
        }
        for(int i=0;i<hurt.length;i++)flash[i]=silhouette(hurt[i]);
    }
    static BufferedImage silhouette(BufferedImage sprite){
        var mask=new BufferedImage(sprite.getWidth(),sprite.getHeight(),BufferedImage.TYPE_INT_ARGB_PRE);
        var canvas=mask.createGraphics();
        canvas.drawImage(sprite,0,0,null);
        canvas.setComposite(AlphaComposite.SrcIn);
        canvas.setColor(Ink.BONE);canvas.fillRect(0,0,sprite.getWidth(),sprite.getHeight());
        canvas.dispose();
        return mask;
    }

    // 存档缩略图保留上半身，战绩与典藏的小头像则单独取脸部。
    private void loadPortrait(Loadout.Job job,String name,int x,int y,int size){
        int i=job.ordinal();
        var image=read("portrait-"+name);
        portraits[i]=image;
        var half=sample(image,image.getWidth()/2,image.getHeight()/2);
        smallPortraits[i]=half;
        thumbnails[i]=sample(half.getSubimage(0,0,half.getWidth(),half.getWidth()),256,256);
        var face=image.getSubimage(x,y,size,size);
        avatars[i]=sample(sample(sample(face,184,184),92,92),46,46);
        var banner=selection[i];
        int left=(int)(banner.getWidth()*(i==0?.606:i==1?.565:.545));
        int width=(int)(banner.getWidth()*.218);
        selectFaces[i]=sample(banner.getSubimage(left,0,width,width*110/86),129,165);
    }

    BufferedImage portrait(int i,double pixelWidth){
        return pixelWidth<=smallPortraits[i].getWidth()?smallPortraits[i]:portraits[i];
    }

    private void loadCards(String hero,int job){
        var originals=read(hero+"-cards");
        int h=originals.getHeight()/3;
        BufferedImage[][] sets={strikes,signature,recovery};
        for(int row=0;row<3;row++)
            sets[row][job]=sample(originals.getSubimage(0,row*h+3,originals.getWidth(),h-6),396,218);

        loadSheet(read(hero+"-techniques"),techniques[job]);
        loadSheet(read(hero+"-forms"),forms[job]);
    }

    private void loadSheet(BufferedImage atlas,BufferedImage[] tiles){
        int[] x={0,atlas.getWidth()/3,atlas.getWidth()*2/3,atlas.getWidth()};
        int[] y={0,atlas.getHeight()/3,atlas.getHeight()*2/3,atlas.getHeight()};
        for(int i=0;i<9;i++){
            int col=i%3,row=i/3;
            var tile=atlas.getSubimage(x[col]+5,y[row]+5,x[col+1]-x[col]-10,y[row+1]-y[row]-10);
            tiles[i]=tile;
            // 小牌面先降采样一档，避免细线与高光在扇形旋转时闪烁。
            miniatures.put(tile,sample(tile,tile.getWidth()/2,tile.getHeight()/2));
        }
    }

    static BufferedImage pose(BufferedImage sheet,int x,int y,int w,int h,int... bounds) {
        BufferedImage frame=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=frame.createGraphics();
        g.translate(-x,-y);
        if(bounds.length>0)g.clip(Ink.poly(bounds));
        g.drawImage(sheet,0,0,null);
        g.dispose();
        return frame;
    }
    static BufferedImage sample(BufferedImage image,int w,int h) {
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image,0,0,w,h,null);
        g.dispose();
        return out;
    }
    private static BufferedImage read(String name) {
        try (var in = Art.class.getResourceAsStream("/art/"+name+".png")) {
            return ImageIO.read(Objects.requireNonNull(in, "缺少图片 "+name));
        } catch (IOException e) { throw new IllegalStateException(name,e); }
    }
    private static void matte(BufferedImage sheet,int low,int high) {
        int[] row=new int[sheet.getWidth()];
        for(int y=0;y<sheet.getHeight();y++){
            sheet.getRGB(0,y,row.length,1,row,0,row.length);
            for(int j=0;j<row.length;j++){
                int a=((row[j]>>>24)-low)*255/(high-low);
                if(low>180){
                    int white=Math.min((row[j]>>16)&255,Math.min((row[j]>>8)&255,row[j]&255));
                    a=Math.min(a,(246-white)*10);
                }
                row[j]=(row[j]&0xffffff)|(Math.max(0,Math.min(255,a))<<24);
            }
            sheet.setRGB(0,y,row.length,1,row,0,row.length);
        }
    }
}
