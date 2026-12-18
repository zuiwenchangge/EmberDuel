package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 整备和奖励只组织现有动作。翻页、查看掉落和返回均不触发存档。 */
final class RaidLobby {
    private static final Color DEEP=c(0x071322),SEA=c(0x77dbe7),DIM=c(0xb1cbd4),
            SUN=c(0xffda80),MINT=c(0x92eed2),RED=c(0xffa18f);
    private final Graphics2D g;
    private final RaidView v;
    private final RaidPaint p;
    private final Raid r;
    private final Art art;

    RaidLobby(Graphics2D g,RaidView v,Art art){
        this.g=g;this.v=v;this.r=v.r;this.p=v.paint;this.art=art;
    }

    void draw(){
        if(v.spoils()){
            loot();
            RelicIcon.raid(g,v,art,108,54);
        }
        else if(v.step==Step.STARTER)starter();
        else outfit();
    }
    private void left(String s,int x,int y,int w,int size,Color color){
        while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(s)>w)size--;
        text(g,s,x+g.getFontMetrics(font(UI,size)).stringWidth(s)/2,y,UI,size,color);
    }
    private void image(BufferedImage img,int x,int y,int w,int h,Color rim){
        Shape border=cut(x,y,w,h,7),old=g.getClip();
        g.clip(border);p.cover(img,x,y,w,h);g.setClip(old);
        line(g,rim,1.5f,border);
    }
    private void hud(String back){
        rect(g,grad(0,alpha(DEEP,.96),78,alpha(c(0x0e2a3b),.88)),0,0,1440,78);
        rect(g,alpha(SEA,.48),0,77,1440,1);
        p.button(BACK,back,110,39,172,false);
        if(v.homeVault){
            icon(g,"crest",255,39,1.2,SUN);
            left(v.ui.player,293,38,304,21,BONE);
        }else{
            image(art.selectFaces[r.job],226,10,52,58,GOLD);
            left(HeroSelect.NAMES[r.job]+"  ·  "+Raid.JOBS[r.job],296,38,200,21,BONE);
            icon(g,"heart",529,38,.95,RED);
            left(""+r.startingHealth(),555,38,70,21,BONE);
        }
        g.drawImage(art.wares[7],628,14,48,48,null);
        left("金库  "+r.bank,682,38,195,20,SUN);
        String step=switch(v.step){
            case STARTER -> "第二步    选择初始牌";
            case PACK -> "第三步    出发准备";
            default -> (v.library?"牌库":"收藏品")+"    "+v.supplies.size()+" / "+v.filter.total+(v.library?" 张":" 件");
        };
        text(g,step,1060,39,KAI,26,SUN);
        p.button(GUIDE,"手记 [H]",1342,39,145,false);
    }
    private boolean row(int id,int x,int y,int w,int h,boolean selected){
        boolean hot=p.hit(id,x,y,w,h);
        boolean active=selected||hot;
        var shape=cut(x,y,w,h,12);
        if(active)line(g,alpha(GOLD,.22),9,shape);
        Color top=active?c(0x506954):c(0x14516a),bot=active?c(0x284143):c(0x082434);
        fill(g,grad(y,alpha(top,.92),h,alpha(bot,.90)),shape);
        line(g,active?SUN:alpha(SEA,.78),active?2.5f:1.4f,shape);
        rect(g,alpha(active?BONE:SEA,.38),x+13,y+2,w-26,1);
        return hot;
    }

    private void starter(){
        SceneCache.draw(g,art.oracle,0,0,1440,810);
        rect(g,grad(333,alpha(DEEP,0),477,alpha(DEEP,.73)),0,333,1440,477);
        hud("返回选人");
        glow(g,720,421,151,alpha(DEEP,.7));
        text(g,"星鲸的赠礼",720,397,BRUSH,58,SUN);
        rule(g,720,437,201);
        fill(g,alpha(DEEP,.81),cut(402,453,636,45,21));
        text(g,"从下方选一张加入牌组，另有 3 张打击和 3 张防御。",720,475,UI,20,BONE);
        int[] codes=r.starters();
        for(int i=0;i<codes.length;i++){
            int code=codes[i],x=i<3?72:732,y=510+94*(i%3);
            boolean active=code==r.starter;
            boolean hot=row(v.starterId(i),x,y,636,86,active);
            image(p.smallCard(code),x+12,y+9,112,68,active||hot?SUN:SEA);
            String style=Forms.series(code)?Forms.NAMES[r.job][Forms.style(code)]+"流":"辅助";
            left(RaidCards.name(code),x+142,y+24,177,24,SUN);
            left(style+"   ·   "+RaidCards.cost(code)+" 费",x+324,y+24,205,18,SEA);
            left(RaidCards.desc(code),x+142,y+59,430,18,BONE);
            line(g,alpha(hot?SUN:DIM,.54),1.4f,cut(x+582,y+24,37,36,7));
            text(g,""+(i+1),x+600,y+42,NUM,20,hot?SUN:BONE);
        }
    }

    private void banner(String heading,int y){
        Graphics2D a=(Graphics2D)g.create();
        a.translate(720,y);
        for(int side:new int[]{1,-1}){
            a.scale(side,1);
            Shape tail=poly(162,31,282,42,261,68,280,96,169,84);
            fill(a,grad(34,c(0xd2a977),55,c(0x9e6947)),tail);
            line(a,c(0x563725),3,tail);
            fill(a,c(0x613f2b),poly(172,57,223,78,175,87));
        }
        a.scale(-1,1);
        var scroll=new Path2D.Double();
        scroll.moveTo(-220,17);scroll.quadTo(0,-15,220,17);
        scroll.lineTo(220,79);scroll.quadTo(0,48,-220,79);scroll.closePath();
        line(a,c(0x372624),7,scroll);
        fill(a,grad(1,c(0xffdfa2),79,c(0xc28a54)),scroll);
        line(a,c(0xffe6b4),2,scroll);
        for(int side:new int[]{-1,1}){
            gem(a,side*170,40,7,c(0x835330));
            gem(a,side*148,39,3,c(0x835330));
        }
        a.setFont(font(KAI,38));a.setColor(c(0x42271d));
        a.drawString(heading,-a.getFontMetrics().stringWidth(heading)/2,49);
        a.dispose();
    }
    private void arrow(int id,String label,int y,boolean skip){
        boolean hot=p.hit(id,1142,y,250,78);
        Shape b=poly(1142,y+9,1320,y+9,1315,y-4,1392,y+39,1315,y+82,
                1320,y+69,1142,y+69,1153,y+39);
        line(g,alpha(DEEP,.9),8,b);
        fill(g,grad(y,skip?c(0xbf4842):c(0x308488),74,skip?c(0x722126):c(0x164250)),b);
        line(g,hot?SUN:skip?c(0xd87958):SEA,hot?3:1.5f,b);
        text(g,label,1254,y+38,KAI,28,hot?SUN:BONE);
    }
    private void loot(){
        var m=r.route;
        Stage.backdrop(g,art,r.map,true);
        rect(g,alpha(DEEP,.37),0,0,1440,810);
        art.attacks[r.job].idle(g,CombatMotion.HERO,Stage.RAID_FLOOR,Stage.HERO_SIZE);
        rect(g,grad(78,alpha(DEEP,.39),732,alpha(c(0x020612),.81)),0,78,1440,732);
        rect(g,alpha(DEEP,.96),0,0,1440,77);
        rect(g,alpha(SEA,.46),0,76,1440,1);
        p.button(BACK,v.prize==0?"返回 [Esc]":"返回战利品",102,38,156,false);
        p.header();
        int n=m.rewardCount();
        RaidItem target=v.prize>0?m.find(v.prize-1):null;
        int y=152;
        Shape frame=cut(462,y+43,516,497,22);
        line(g,alpha(c(0x020912),.8),12,frame);
        fill(g,grad(y,c(0x385e67),524,c(0x153342)),frame);
        line(g,c(0x658586),2,frame);
        Shape inner=cut(478,y+72,484,451,13);
        fill(g,grad(y,c(0x0d2530),480,c(0x070f19)),inner);
        line(g,c(0x07151f),5,inner);line(g,alpha(GOLD,.45),1,inner);
        for(int side:new int[]{470,970})gem(g,side,y+290,5,GOLD);
        banner(v.prize==0?"战 利 品":target==null?"选择临时牌":target.name,y);
        int top=y+105;
        if(v.prize==0){
            if(m.info.startsWith("胜利")){
                row(-1,494,top,452,68,true);
                g.drawImage(art.wares[7],503,top+4,60,60,null);
                left(m.info.replace("胜利 · ","").split(" · 实体牌")[0],576,top+33,258,20,BONE);
                text(g,"已到账",885,top+34,UI,17,SUN);
                top+=81;
            }
            for(int i=0;i<m.remaining();i++){
                var item=m.find(i);
                row(DROP+i,494,top,452,75,false);
                SalvagePaint.iconFor(g,art,r.job,item,535,top+38,54);
                left(item.label()+(item.card()?"   ·   实体牌":""),578,top+18,312,20,SUN);
                RaidText.effect(g,item.effect(),578,top+51,322,42,17,false);
                text(g,"›",921,top+36,NUM,29,SEA);
                top+=86;
            }
            if(n>0){
                row(TAKE_CARD,494,top,452,75,false);
                icon(g,"book",535,top+38,1.6,SUN);
                left("将一张临时牌加入牌组",578,top+22,310,21,SUN);
                left("三选一  ·  封印后才能带回牌库",578,top+52,316,17,BONE);
                text(g,"›",921,top+36,NUM,29,SEA);
            }
            if(n==0&&m.remaining()==0){
                p.sprite(art.collectibles[14],720,499,162,144);
                text(g,"已领取全部战利品",720,535,UI,21,MINT);
            }
            int choice=0;
            for(int j=n;j<v.actions.size();j++)if(v.actions.get(j).item()==null){
                boolean skip=m.floor<15&&(n>0||m.remaining()>0);
                arrow(FIRST+j,skip?"跳过剩余":v.actions.get(j).label(),564+choice++*107,skip);
            }
        }else if(target==null){
            text(g,"选择一张牌，立即加入本局牌组",720,top+14,UI,20,DIM);
            for(int i=0;i<n;i++){
                var a=v.actions.get(i);
                int code=m.rewardCode(i),ay=top+50+i*92;
                choice(a,i,ay,82);
                image(p.smallCard(code),503,ay+11,85,59,SEA);
                left(a.label()+"    "+Raid.JOBS[RaidCards.job(code)]+" · "+RaidCards.cost(code)+" 费",602,ay+24,324,20,a.run()==null?RED:SUN);
                RaidText.effect(g,a.run()==null?"牌组已满或职业不符，请先调整行囊":RaidCards.desc(code),602,ay+57,332,42,17,false);
            }
        }else{
            SalvagePaint.iconFor(g,art,r.job,target,537,top+34,64);
            left(target.label()+(target.card()?"   ·   "+target.profession()+"   "+RaidCards.cost(target.code)+" 费":""),586,top+13,345,21,SUN);
            RaidText.effect(g,target.effect(),586,top+51,350,44,17,false);
            top+=92;
            for(int j=n;j<v.actions.size();j++){
                var a=v.actions.get(j);
                if(a.item()!=target)continue;
                choice(a,j,top,67);
                left(a.operation(),515,top+33,129,20,a.run()==null?RED:SUN);
                left(a.run()==null?a.detail():hint(a),654,top+33,276,17,BONE);
                top+=78;
            }
        }
        rule(g,720,613,170);
        text(g,r.summary(),720,643,UI,17,DIM);
        if(v.prize!=0)text(g,"按 Esc 返回战利品",720,740,UI,18,BONE);
    }
    private void choice(RaidAction a,int j,int y,int height){
        if(a.run()!=null)row(FIRST+j,494,y,452,height,false);
        else{
            Shape b=cut(494,y,452,height,12);
            fill(g,alpha(DIM,.07),b);line(g,alpha(DIM,.24),1,b);
        }
    }
    private String hint(RaidAction a){
        var item=a.item();
        return switch(a.label().split(" ")[0]){
            case "激活"->"占一格遗物槽，阵亡丢失";
            case "入组"->"战斗中抽取，阵亡丢失";
            case "穿戴"->r.active?a.detail():item.equipment()?"装备生效，可单独投保":"扩展背包，阵亡丢失";
            case "装包"->"占 "+item.size+" 格，阵亡丢失";
            case "入箱"->"阵亡保留，取出后才能用";
            case "撤回"->"取消携带和投保";
            case "出售"->"获得 "+item.value+" 金，出售后无法找回";
            case "投保"->"花费 "+item.premium()+" 金，阵亡返还原件";
            case "退保"->"不再收取 "+item.premium()+" 金保费";
            default->"揭晓卡牌和品质";
        };
    }

    private void panel(int x,int y,int w,int h){
        var b=cut(x,y,w,h,16);
        fill(g,grad(y,alpha(c(0x142e3f),.96),h,alpha(DEEP,.97)),b);
        line(g,alpha(SEA,.38),1.3f,b);
        rect(g,alpha(GOLD,.69),x+18,y,w-36,1);
    }
    private void outfit(){
        boolean vault=v.step==Step.STORAGE;
        SceneCache.draw(g,art.maps[r.map],0,0,1440,810);
        rect(g,alpha(DEEP,.63),0,0,1440,810);
        hud(v.homeVault?"返回主菜单":vault?"返回准备":"重选初始牌");
        if(vault&&v.library){gallery();return;}
        if(vault){
            panel(52,112,785,555);panel(861,112,527,555);
            filters();
            if(v.supplies.isEmpty()){
                text(g,v.filter.total==0?"尚未带回收藏品":"没有符合条件的结果",445,394,KAI,30,DIM);
                if(v.filter.total>0)p.button(RaidFilter.RESET,"清空筛选",445,468,182,false);
                empty(1126);
            }else grid(82,267,245,85);
            if(!v.supplies.isEmpty())detail(v.supplies.get(v.selected));

        }else{
            panel(52,112,652,555);panel(730,112,658,555);
            left("目的地",86,157,146,29,SUN);
            left(v.actions.get(r.map).detail(),239,158,433,18,DIM);
            for(int i=0;i<3;i++){
                int x=85+198*i;
                boolean hot=p.hit(FIRST+i,x,198,188,103);
                image(art.maps[i],x,198,188,103,SEA);
                var b=cut(x,198,188,103,7);
                fill(g,grad(198,alpha(DEEP,r.map==i?0:.38),103,alpha(DEEP,.95)),b);
                line(g,hot||r.map==i?SUN:alpha(DIM,.44),r.map==i?3:1,b);
                text(g,Raid.MAPS[i],x+94,276,UI,22,i==r.map?SUN:BONE);
                if(i==r.map)gem(g,x+169,216,8,SUN);
            }
            for(int i=0;i<2;i++){
                int x=85+i*298;
                row(FIRST+9+i,x,329,287,91,r.wanderer==(i==1));
                left(i==0?"常规远征":"流浪者",x+19,357,241,23,SUN);
                left(i==0?"可带卡牌、收藏品和金币":"空手出发，借用 12 格背包",x+19,394,251,18,BONE);
            }
            image(p.smallCard(r.starter),86,452,102,65,GOLD);
            left("初始牌组   ·   "+RaidCards.name(r.starter),205,468,314,21,BONE);
            left("另有打击 × 3 和防御 × 3",205,503,303,18,DIM);
            p.button(CHANGE_CARD,"换一张",599,484,137,false);
            rule(g,377,549,293);
            left("携带金币",85,589,187,22,SUN);
            if(r.wanderer)left("流浪者不携带金币",290,590,377,20,DIM);
            else{
                p.button(enabled(14),"− 100",328,589,118,false);
                text(g,""+r.carry,468,590,NUM,25,BONE);
                p.button(enabled(13),"+ 100",608,589,118,false);
            }
            String tip=r.carry==1000?"已达携带上限。":r.bank-r.carry-r.fee()<100?"可用余额不足 100 金。":"最多携带 1000 金。";
            String extra=r.city.bonusGold(r.map)>0?"  展品赠金 +"+r.city.bonusGold(r.map):"";
            left((r.wanderer?"金库余额不变":tip+"阵亡后携带的金币全部丢失。")+extra,86,632,585,17,DIM);
            left("本局行装 · 遗物 "+r.plannedRelics()+"/2",764,155,258,25,SUN);
            p.button(VAULT,"收藏品",1113,155,145,false);
            p.button(LIBRARY,"牌库",1280,155,145,true);
            if(v.supplies.isEmpty())empty(1059);
            else{
                grid(755,214,151,87);
                var i=v.supplies.get(v.selected);
                left(i.label()+"  ·  "+i.slot,764,543,i.equipment()?276:361,20,SUN);
                for(int j=0;j<v.actions.size();j++){
                    var a=v.actions.get(j);
                    if(a.item()!=i||!a.group().equals("整备"))continue;
                    boolean undo=a.label().startsWith("撤回");
                    p.button(FIRST+j,undo?"撤回":i.insured?"取消投保":"投保 "+i.premium()+" 金",
                        undo?1305:1150,542,undo?100:181,false);
                }
                left(i.insured?"已投保，阵亡返还原件":i.slot.equals("保险箱")?"阵亡保留，取出后才能用":i.equipment()&&i.slot.equals("装备")?"阵亡丢失，可在此投保。出发后保费不退。":"阵亡丢失  ·  "+i.effect(),764,592,592,18,DIM);
            }
            if(!r.wanderer&&(r.carry>0||!v.supplies.isEmpty()))
                p.button(FIRST+15,"全部撤回",1272,632,166,false);
        }
        rect(g,alpha(DEEP,.97),0,690,1440,120);
        rect(g,alpha(GOLD,.5),0,690,1440,1);
        if(v.homeVault){
            left(r.active?"远征进行中   ·   "+Raid.MAPS[r.map]+"   ·   第 "+r.route.floor+" 层":
                    r.wanderer?"流浪者远征   ·   空手出发":
                    "常规远征   ·   预选 "+r.vault.stream().filter(i->!i.slot.isEmpty()).count()+" 件行装",65,726,930,22,SUN);
            left(r.active?"远征结束后可整理物品。点击「继续远征」回到本局。":
                    r.wanderer?"要带入卡牌或收藏品，请在出发准备中改选常规远征。":"预选的物品在出发时才会带走，可在出发准备中撤回或投保。",65,772,1000,19,DIM);
            p.button(OPEN,r.active?"继续远征":"进入远征",1264,750,238,true);
            return;
        }
        left("实体牌  "+r.plannedCards()+" / 3      点数  "+r.points()+" / 5      背包  "+r.planned("背包")+" / "+r.plannedBag()+
                "      保险箱  "+r.planned("保险箱")+" / "+(r.wanderer?1:r.capacity()),65,726,752,20,BONE);
        left("保费 "+r.fee()+" 金     阵亡损失 "+r.risk()+" 金     已保护 "+r.protectedValue()+" 金",65,772,745,20,r.risk()>0?RED:MINT);
        var depart=v.actions.get(11);
        left(depart.run()==null?depart.detail():"出发后金库剩余 "+(r.bank-r.carry-r.fee())+" 金",803,751,319,19,depart.run()==null?RED:DIM);
        p.button(vault?PACK_DONE:enabled(11),vault?"完成整备":r.carry+r.fee()==0?"免费出发":"确认出发",1264,750,238,true);
    }
    private int enabled(int index){return v.actions.get(index).run()==null?-1:FIRST+index;}
    private void empty(int x){
        glow(g,x,341,165,alpha(SEA,.13));
        p.sprite(art.collectibles[14],x,432,200,175);
        boolean storage=v.step==Step.STORAGE;
        String heading=storage?"远征收藏品":r.wanderer?"流浪者轻装出发":"尚未携带物品";
        text(g,heading,x,476,KAI,30,SUN);
        String hint=storage?"成功撤离后，可在这里管理装备和物资。":
                r.wanderer?"背包 12 格，保险箱 1 格，营地物品不会带入。":
                r.vault.isEmpty()?"可直接出发。搜到物资后，在第 5 层撤离。":"可直接出发，也可以从收藏品和牌库选取行装。";
        text(g,hint,x,525,UI,18,BONE);
        rule(g,x,569,164);
    }
    private void tab(int id,String label,int x,int y,int w,boolean selected,Color hue){
        boolean hot=p.hit(id,x,y,w,35);
        Shape border=cut(x,y,w,35,7);
        fill(g,alpha(hue,selected?.23:hot?.15:.045),border);
        line(g,selected||hot?hue:alpha(hue,.24),selected?2:1,border);
        text(g,label,x+w/2,y+17,UI,18,selected||hot?hue:DIM);
    }
    private void filters(){
        var f=v.filter;
        tab(VAULT,"收藏品",82,128,127,!v.library,SUN);
        tab(LIBRARY,"牌库",218,128,127,v.library,SUN);
        String[] orders=new String[]{"默认","低 → 高","高 → 低"};
        left("排序",464,145,56,17,DIM);
        for(int i=0;i<3;i++)tab(RaidFilter.ORDER+i,orders[i],518+i*98,128,91,f.order==i,SEA);
        String[] types=RaidFilter.ITEMS;
        left("类别",83,192,63,17,DIM);
        for(int i=0;i<types.length;i++)tab(RaidFilter.TYPE+i,types[i],141+i*95,175,89,f.type==i,SEA);
        left("品质",83,235,63,17,DIM);
        int count=RaidFind.QUALITY.length+1;
        int w=666/count;
        for(int i=0;i<count;i++){
            String name=i==0?"全部":RaidFind.QUALITY[i-1];
            tab(RaidFilter.RANK+i,name,141+i*w,218,w-7,f.rank==i,i==0?SEA:RaidFind.COLOR[i-1]);
        }
    }
    private void grid(int x,int y,int w,int h){
        boolean vault=v.step==Step.STORAGE;
        int cols=vault?3:4;
        for(int k=0;k<PER_PAGE;k++){
            int j=v.page*PER_PAGE+k,bx=x+k%cols*w,by=y+k/cols*h;
            if(j>=v.supplies.size()){
                line(g,alpha(SEA,.12),1,cut(bx,by,w-10,h-9,8));
                continue;
            }
            var i=v.supplies.get(j);
            Color hue=RaidFind.COLOR[RaidFind.tier(i)];
            boolean hot=p.hit(ITEM+k,bx,by,w-10,h-9);
            Shape border=cut(bx,by,w-10,h-9,9);
            fill(g,grad(by,alpha(hue,j==v.selected?.29:.11),h,alpha(DEEP,.8)),border);
            line(g,hot||j==v.selected?SUN:alpha(hue,.4),hot||j==v.selected?2:1,border);
            int size=vault?56:39,start=bx+(vault?78:52);
            SalvagePaint.iconFor(g,art,r.job,i,bx+size/2+9,by+(h-9)/2,size);
            left(RaidFind.name(i),start,by+h/2-19,bx+w-start-16,vault?19:16,hue);
            String status=i.slot.isEmpty()?(i.card()?i.profession()+" · "+RaidCards.cost(i.code)+"费 · "+i.points()+"点":i.value+" 金"):i.slot+(i.insured?" · 已保":"");
            left(status,start,by+h/2+11,bx+w-start-16,vault?17:15,i.slot.isEmpty()?DIM:MINT);
        }
        if(v.lastPage()>0){
            int cy=vault?632:493,cx=vault?445:1058;
            p.button(v.page==0?-1:PREV,"上一页",cx-137,cy,109,false);
            text(g,(v.page+1)+" / "+(v.lastPage()+1),cx,cy,UI,18,BONE);
            p.button(v.page==v.lastPage()?-1:NEXT,"下一页",cx+137,cy,109,false);
        }
    }
    private void detail(RaidItem item){
        var hue=RaidFind.COLOR[RaidFind.tier(item)];
        if(r.active&&!item.inLibrary()){
            glow(g,1125,270,205,alpha(hue,.21));
            SalvagePaint.iconFor(g,art,r.job,item,1125,268,219);
            text(g,RaidFind.name(item),1125,411,KAI,32,hue);
            text(g,RaidFind.QUALITY[RaidFind.tier(item)]+"    ·    "+RaidFind.appraisal(item),1125,457,UI,18,BONE);
            rule(g,1125,490,193);
            RaidText.effect(g,item.effect(),1125,536,453,68,20,true);
            text(g,"留在营地，本次远征阵亡也会保留",1125,610,UI,18,MINT);
            return;
        }
        glow(g,960,185,84,alpha(hue,.19));
        SalvagePaint.iconFor(g,art,r.job,item,960,185,108);
        left(RaidFind.name(item)+(item.card()?"   ·   "+item.profession():""),1034,163,330,25,hue);
        left(RaidFind.QUALITY[RaidFind.tier(item)]+"  ·  "+item.value+" 金  ·  "+item.size+" 格"+(item.card()?"  ·  "+item.points()+" 点":""),1034,207,322,18,DIM);
        RaidText.effect(g,item.card()?RaidCards.cost(item.code)+" 费    "+item.effect():item.effect(),897,266,456,50,19,false);
        rule(g,1125,303,228);
        if(r.active){
            left("已留在营地，本次远征阵亡也会保留。",897,348,456,20,MINT);
            return;
        }
        left(item.slot.isEmpty()?"留在营地  ·  选择下方操作":"本局带入  ·  "+item.slot+(item.insured?"  ·  已投保":""),897,342,456,20,MINT);
        int y=operations(item,893,373);
        if(v.homeVault&&item.kind.equals("treasure")&&item.code>0&&item.code<=21&&item.slot.isEmpty()){
            boolean shown=r.city.has((item.code-1)/3,(item.code-1)%3);
            p.button(CityView.EXHIBIT,shown?"已陈列  ·  查看收藏馆":"前往收藏馆陈列",1124,y+26,460,false);
        }
        if(item.slot.equals("装备")&&item.equipment())
            left("在出发准备中点选这件装备即可投保。",897,y+26,460,18,DIM);
    }
    private int operations(RaidItem item,int x,int y){
        for(int j=0;j<v.actions.size();j++){
            var a=v.actions.get(j);
            if(a.item()!=item||a.group().equals("整备"))continue;
            if(a.run()==null&&a.label().equals(item.label())){
                left(item.inLibrary()&&r.wanderer?"流浪者无法携带卡牌":a.detail(),x+4,y+27,456,18,RED);
            }else{
                boolean sale=a.group().equals("出售");
                boolean hot=p.hit(enabled(j),x,y,462,57);
                Color hue=sale?RED:a.run()==null?DIM:SEA;
                Shape b=cut(x,y,462,57,9);
                fill(g,alpha(hue,hot?.22:.07),b);line(g,hot?SUN:alpha(hue,.55),1,b);
                left(a.operation(),x+19,y+28,120,20,hot?SUN:hue);
                left(a.run()==null?a.detail():hint(a),x+151,y+28,296,17,a.run()==null?RED:BONE);
            }
            y+=68;
        }
        return y;
    }
    private void gallery(){
        var f=v.filter;
        rect(g,grad(78,alpha(DEEP,.96),104,alpha(DEEP,0)),0,78,1440,104);
        tab(VAULT,"收藏品",55,106,112,false,SUN);
        tab(LIBRARY,"牌库",173,106,112,true,SUN);
        left("职业",345,106,63,17,DIM);
        left("等级",345,147,63,17,DIM);
        for(int i=0;i<RaidFilter.CARDS.length;i++){
            int x=404+i*101;
            tab(RaidFilter.TYPE+i,RaidFilter.CARDS[i],x,88,94,f.type==i,SEA);
            tab(RaidFilter.RANK+i,RaidFilter.GRADES[i],x,129,94,f.rank==i,i==0?SEA:RaidFind.COLOR[i-1]);
        }
        String[] sort={"默认","D → S","S → D"};
        for(int i=0;i<3;i++)tab(RaidFilter.ORDER+i,sort[i],1071+i*104,106,98,f.order==i,SEA);
        int start=v.page*PER_PAGE,n=Math.min(PER_PAGE,v.supplies.size()-start);
        if(n==0){
            if(f.total>0){
                text(g,"没有符合条件的卡牌",720,376,KAI,31,SUN);
                p.button(RaidFilter.RESET,"清空筛选",720,457,176,false);
            }else{
                RaidCardFace.draw(g,p,-1,720,233,.85,false,false,"");
                text(g,"还没有带回的卡牌",720,521,KAI,30,SUN);
                text(g,"远征中拾取实体牌，或用卷轴封印临时牌，成功撤离后即可收藏。",720,571,UI,20,BONE);
            }
        }
        for(int k=0;k<n;k++){
            var item=v.supplies.get(start+k);
            int count=Math.min(6,n-k/6*6),x=720+109*(2*(k%6)-count+1),y=186+269*(k/6);
            boolean hot=p.hit(ITEM+k,x-94,y,188,254);
            boolean carried=!item.slot.isEmpty();
            RaidCardFace.draw(g,p,item.card()?item.code:-1,x,y-(hot?7:0),.91,hot||carried,item.foil,
                    carried?"已选 · "+item.slot:"带入 "+item.points()+" 点");
        }
        rect(g,alpha(DEEP,.94),0,728,1440,82);
        rect(g,alpha(GOLD,.55),0,728,1440,1);
        left(r.active?"远征进行中   ·   仅可查看":r.wanderer?"流浪者   ·   空手出发":
             "已选  "+r.plannedCards()+" / 3 张     带入点数  "+r.points()+" / 5",58,767,435,21,SUN);
        if(v.lastPage()>0){
            p.button(v.page>0?PREV:-1,"上一页",585,768,128,false);
            text(g,(v.page+1)+" / "+(v.lastPage()+1),720,768,UI,19,BONE);
            p.button(v.page<v.lastPage()?NEXT:-1,"下一页",855,768,128,false);
        }else if(n>0)text(g,"点选卡牌查看详情",720,768,UI,18,DIM);
        p.button(v.homeVault?OPEN:PACK_DONE,v.homeVault?r.active?"继续远征":"进入远征":"完成整备",1264,768,238,true);
        if(v.cardOpen)inspect(v.supplies.get(v.selected));
    }
    private void inspect(RaidItem item){
        v.ui.buttons.clear();
        rect(g,alpha(c(0x030915),.86),0,0,1440,810);
        glow(g,468,393,415,alpha(SEA,.19));
        RaidCardFace.draw(g,p,item.card()?item.code:-1,456,151,1.8,true,item.foil,
                item.slot.isEmpty()?"带入 "+item.points()+" 点":"已选 · "+item.slot);
        panel(687,111,532,586);
        left(item.label(),722,154,300,29,SUN);
        p.button(BACK,"关闭 [Esc]",1119,154,145,false);
        left(item.value+" 金   ·   占 "+item.size+" 格"+(item.card()?"   ·   带入消耗 "+item.points()+" 点":""),722,205,454,20,BONE);
        RaidText.effect(g,item.card()?item.effect():"鉴定后揭晓卡牌和等级，也可直接出售。",722,266,460,67,20,false);
        rule(g,951,311,226);
        if(r.active){
            left("已留在营地，远征结束后可整理。",722,341,455,21,MINT);
            return;
        }
        left(item.slot.isEmpty()?"已选 "+r.plannedCards()+" / 3 张    ·    带入点数 "+r.points()+" / 5":"本局带入   ·   "+item.slot,722,345,455,20,MINT);
        operations(item,721,381);
    }
}
