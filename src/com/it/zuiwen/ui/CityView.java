package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 主城页只保留浏览位置。确认时根据同一版存档副本重新生成交易。 */
final class CityView {
    static final int TAB=600,SECTION=620,ROW=630,APPLY=640,EXHIBIT=641;
    private static final int PER=8;
    private static final Color DEEP=c(0x071424),AQUA=c(0x91e1dc),MIST=c(0xbdd4dd),SUN=c(0xffda8e);
    private static final String[] GLYPH={"book","gear","crest","sword","crown","shield"};
    private static final String[] BUILD_ICON={"book","shield","sword","gear","crown","crest","heart"};
    private static final String[] GUIDE={"同一藏品只能陈列一次，效果在对应地图自动生效",
        "每座建筑最高二级，升级消耗金币与指定藏品","材料来自仓库，已整备和珍藏库内的物品不会被扣除",
        "仅显示可加工的闲置物品，合成不会消耗闪卡或强化牌","买入物品直接入库，出售前请确认名称与价格",
        "珍藏库与原仓库分开存放，取出后可再次使用"};
    final RaidView v;
    int tab,section,index;
    private String message="";
    private List<City.Row> rows=List.of();
    private Graphics2D g;
    private Art art;
    CityView(RaidView v){this.v=v;}
    void reset(){tab=section=index=0;message="";rows=List.of();}
    ArrayList<RaidAction> actions(Raid model){
        var entries=model.city.rows(model,tab,section);
        if(model==v.r)rows=entries;
        var actions=new ArrayList<RaidAction>();
        for(var row:entries)actions.add(new RaidAction("主城",row.action()+" · "+row.name(),
            row.detail(),model.active?null:row.run(),true,row.item()));
        return actions;
    }
    void receipt(Raid next){
        var row=rows.get(index);
        int paid=next.bank-v.r.bank;
        message=row.action()+"成功    "+row.name()+(paid==0?"":"    "+(paid>0?"+":"")+paid+" 金");
        if((tab==2||tab==3&&section==2)&&paid<=0)
            message+="    获得 "+next.vault.get(next.vault.size()-1).label();
        if(tab==0&&next.city.complete(section))message="全套入藏    获得称号「"+City.TITLE[section]+"」    第 10 层营地可挑战隐藏首领";
    }
    void refresh(){index=Math.min(index,Math.max(0,rows.size()-1));}
    private void select(int i){
        index=Math.max(0,Math.min(rows.size()-1,i));message="";
        v.ui.buttons.clear();v.ui.focus=-1;v.ui.repaint();
    }
    void pageBy(int delta){
        int page=index/PER+delta;
        if(page>=0&&page*PER<rows.size())select(page*PER);
    }
    void key(int key){
        if(key>=KeyEvent.VK_1&&key<=KeyEvent.VK_6)click(TAB+key-KeyEvent.VK_1);
        else if(key==KeyEvent.VK_ENTER)click(APPLY);
        else if(key==KeyEvent.VK_LEFT||key==KeyEvent.VK_RIGHT)select(index+(key==KeyEvent.VK_LEFT?-1:1));
        else if(key==KeyEvent.VK_DOWN||key==KeyEvent.VK_UP)select(index+(key==KeyEvent.VK_UP?-1:1)*(tab==0?4:2));
        else if(key==KeyEvent.VK_TAB)click(SECTION+(section+1)%City.SECTIONS[tab].length);
    }
    void click(int id){
        if(id>=TAB&&id<TAB+City.TABS.length){
            tab=id-TAB;section=index=0;message="";v.refresh();
        }else if(id>=SECTION&&id<SECTION+City.SECTIONS[tab].length){
            section=id-SECTION;index=0;message="";v.refresh();
        }else if(id>=ROW&&id<ROW+PER&&index/PER*PER+id-ROW<rows.size()){
            select(index/PER*PER+id-ROW);
        }else if(id==NEXT||id==PREV)pageBy(id==NEXT?1:-1);
        else if(id==APPLY&&!rows.isEmpty()&&v.actions.get(index).run()!=null){
            v.pending=v.actions.get(index);v.pendingId=FIRST+index;
            v.ui.buttons.clear();v.ui.focus=-1;v.ui.repaint();
        }
    }
    private void panel(int x,int y,int w,int h,Color rim,boolean active){
        var shape=cut(x,y,w,h,12);
        fill(g,grad(y,active?c(0x444031):alpha(c(0x173446),.95),h,alpha(DEEP,.97)),shape);
        line(g,alpha(rim,active?1:.48),active?2:1,shape);
        if(active)rect(g,rim,x+16,y,w-32,2);
    }
    private void fit(String label,int x,int y,int width,int size,Color color){
        while(size>13&&g.getFontMetrics(font(UI,size)).stringWidth(label)>width)size--;
        text(g,label,x,y,UI,size,color);
    }
    private void drawIcon(City.Row row,int i,int x,int y,int d){
        if(tab==1&&d<80)icon(g,BUILD_ICON[i],x,y,d/38.,SUN);
        else if(row.item()!=null)SalvagePaint.iconFor(g,art,v.r.job,row.item(),x,y,d);
        else icon(g,GLYPH[tab],x,y,d/36.,SUN);
    }
    void draw(Graphics2D canvas,Art images){
        g=canvas;art=images;
        Raid r=v.r;var c=r.city;var p=v.paint;
        SceneCache.draw(g,art.harbor,0,0,1440,810);
        rect(g,grad(0,alpha(DEEP,.66),810,alpha(DEEP,.9)),0,0,1440,810);
        if(!v.ui.reduced)Skin.sparks(g,v.ui.clock,0,1440);
        rect(g,alpha(DEEP,.92),0,0,1440,78);rect(g,alpha(SUN,.42),0,77,1440,1);
        p.button(BACK,"返回 [Esc]",116,39,170,false);
        text(g,"万象港",323,39,BRUSH,39,SUN);
        text(g,"陈列  "+c.total()+" / 21      委托  "+c.delivered+"      珍藏库  "+c.stored()+" / "+c.slots(),702,39,UI,20,MIST);
        g.drawImage(art.wares[7],951,17,44,44,null);
        fit("可用 "+(r.bank-r.carry-r.fee())+" 金",1087,39,185,20,SUN);
        p.button(OPEN,r.active?"继续远征":"出征整备",1303,39,198,false);
        for(int t=0;t<City.TABS.length;t++){
            int x=38+t*229;
            boolean active=p.hit(TAB+t,x,99,218,58)||t==tab;
            panel(x,99,218,58,active?SUN:AQUA,active);
            icon(g,GLYPH[t],x+40,128,1.07,active?SUN:AQUA);
            text(g,City.TABS[t],x+127,128,UI,23,active?SUN:BONE);
        }
        for(int s=0;s<City.SECTIONS[tab].length;s++){
            int x=40+205*s;
            boolean hot=p.hit(SECTION+s,x,178,196,46);
            text(g,City.SECTIONS[tab][s],x+98,200,KAI,25,section==s?SUN:hot?BONE:MIST);
            if(section==s){rect(g,SUN,x+12,222,172,2);gem(g,x+98,223,5,SUN);}
        }
        String count=tab==0?c.count(section)+" / 7 件":rows.size()+" 项";
        text(g,count,832,202,UI,19,AQUA);
        if(rows.isEmpty()){
            panel(40,248,862,453,AQUA,false);
            p.sprite(art.chest,470,466,180,140);
            String hint=tab==3?new String[]{"选择交易所购入装备，再到铁匠铺锻造","放入可强化的实体牌，最高强化至 +3","收集三张同名 C 或 B 级流派牌进行合成"}[section]:
                tab==5&&section==1?"还没有存入物品":"暂无闲置物品，可先前往远征搜寻";
            text(g,hint,471,530,UI,21,MIST);
        }else{
            for(int j=0;j<PER&&index/PER*PER+j<rows.size();j++){
                int i=index/PER*PER+j;
                var row=rows.get(i);
                if(tab==0)exhibit(i,row);else lineItem(i,j,row);
            }
        }
        if(tab==0)setBonus(c);
        else if(rows.size()>PER){
            p.button(index>=PER?PREV:-1,"上一页",297,679,144,false);
            p.button(index/PER*PER+PER<rows.size()?NEXT:-1,"下一页",646,679,144,false);
            text(g,(index/PER+1)+" / "+((rows.size()+PER-1)/PER),472,679,NUM,21,MIST);
        }else if(!rows.isEmpty()){
            String extra=switch(tab){
                case 1 -> "已建设 "+java.util.stream.IntStream.range(0,7).filter(i->c.level(i)>0).count()+" / 7 座    ·    医疗室加成 +"+(3*c.level(6))+" 生命";
                case 2 -> "已完成 "+c.delivered+" 次委托    ·    同一委托可重复交付";
                case 3 -> "铁匠铺 "+c.level(2)+" 级    ·    卡牌工坊 "+c.level(3)+" 级";
                case 4 -> "交易所 "+c.level(4)+" 级    ·    买入优惠 "+(5*c.level(4))+"%";
                default -> "珍藏库剩余 "+(c.slots()-c.stored())+" 个位置";
            };
            text(g,extra,470,665,UI,19,AQUA);
        }
        detail(r);
        rect(g,alpha(DEEP,.96),0,735,1440,75);
        String hint=r.active?"远征进行中，主城仅供查看。完成本局后可建设和交易。":message.isEmpty()?GUIDE[tab]:message;
        fit(hint,566,771,1080,21,message.isEmpty()?MIST:SUN);
        text(g,"1–6 切换  ·  方向键选择",1252,771,UI,17,AQUA);
        g=null;art=null;
    }
    private void exhibit(int i,City.Row row){
        int x=40+i%4*219,y=249+i/4*178;
        boolean hot=v.paint.hit(ROW+i,x,y,204,163);
        Color hue=RaidFind.COLOR[i];
        boolean shown=v.r.city.has(i,section);
        panel(x,y,204,163,i==index?SUN:hue,hot||i==index);
        glow(g,x+102,y+56,72,alpha(hue,shown?.33:.14));
        drawIcon(row,i,x+102,y+54,78);
        text(g,row.name(),x+102,y+107,UI,21,hue);
        text(g,row.sub(),x+102,y+138,UI,17,shown?SUN:row.run()!=null?AQUA:MIST);
        if(shown)gem(g,x+180,y+20,7,SUN);
    }
    private void setBonus(City c){
        boolean full=c.complete(section);
        int x=799;
        panel(697,427,204,163,SUN,full);
        icon(g,"crown",x,475,1.95,SUN);
        text(g,"套装称号",x,523,UI,16,MIST);
        if(full&&!v.ui.reduced)glow(g,x,552,82,alpha(SUN,.23+.11*Math.sin(v.ui.clock/390.)));
        text(g,City.TITLE[section],x,555,KAI,25,full?SUN:MIST);
        text(g,full?"套装已激活":"集齐七件解锁称号与隐藏首领",470,637,KAI,26,SUN);
        text(g,"第 10 层营地挑战「"+City.BOSS[section]+"」可获得专属实体牌「"+RaidCards.name(30+section)+"」",470,683,UI,20,AQUA);
    }
    private void lineItem(int i,int j,City.Row row){
        int x=40+j%2*437,y=247+j/2*99;
        boolean hot=v.paint.hit(ROW+j,x,y,425,87);
        panel(x,y,425,87,i==index?SUN:AQUA,hot||i==index);
        drawIcon(row,i,x+48,y+43,61);
        fit(row.name(),x+214,y+43,243,21,i==index?SUN:BONE);
        fit(row.sub(),x+366,y+43,102,17,row.run()==null?MIST:AQUA);
    }
    private void detail(Raid r){
        panel(933,182,469,526,SUN,false);
        if(rows.isEmpty()){
            icon(g,GLYPH[tab],1167,385,3,SUN);
            text(g,City.TABS[tab],1167,478,KAI,32,SUN);
            text(g,"在主城建设中升级建筑",1167,531,UI,18,MIST);return;
        }
        var row=rows.get(index);
        var item=row.item();
        Color hue=item==null?SUN:RaidFind.COLOR[RaidFind.tier(item)];
        String caption=tab==0?RaidFind.QUALITY[index]+"  ·  "+item.value+" 金":tab==1?"建筑  ·  "+row.sub():City.SECTIONS[tab][section]+"  ·  "+row.sub();
        text(g,caption,1167,220,UI,18,hue);
        glow(g,1167,332,126,alpha(hue,.22));
        for(int rad:new int[]{85,91})line(g,alpha(hue,.42),1,new Ellipse2D.Double(1167-rad,332-rad,rad*2,rad*2));
        for(int side:new int[]{-1,1})gem(g,1167+side*88,332,6,SUN);
        drawIcon(row,index,1167,332,144);
        fit(row.name(),1167,462,421,30,SUN);
        RaidText.effect(g,row.detail(),1167,535,397,105,20,true);
        String state=r.active?"远征结束后可操作":row.blocked();
        text(g,state==null?"操作前将再次确认":state.startsWith("已永久")?"加成已生效":state,1167,611,UI,18,state==null?AQUA:MIST);
        v.paint.button(state==null?APPLY:-1,row.action(),1167,660,302,true);
    }
}
