package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 同一遗物的查看、封印、收纳操作共用一个格子，跨页仍使用原动作索引。 */
final class KitPaint {
    static List<List<Integer>> tiles(List<RaidAction> actions){
        List<List<Integer>> rows=new ArrayList<>();
        RaidItem previous=null;
        for(int n=0;n<actions.size();n++){
            var item=actions.get(n).item();
            if(item==null||item!=previous)rows.add(new ArrayList<>());
            rows.get(rows.size()-1).add(n);
            previous=item;
        }
        return rows;
    }
    static void draw(Graphics2D g,RaidView v,Art art){
        boolean relics=v.group.equals("遗物");
        var list=tiles(v.actions);
        int cols=relics?3:4, step=1368/cols,w=step-18,per=cols*2;
        boolean offer=relics&&!v.r.kit.chosen&&list.size()==3;
        if(offer)text(g,"选择一件开局遗物",720,211,KAI,36,GOLD);
        for(int n=0;n<per&&n+per*v.page<list.size();n++){
            var tile=list.get(n+per*v.page);
            int index=tile.get(0),cx=36+step/2+n%cols*step,y=offer?272:157+248*(n/cols);
            var a=v.actions.get(index);var item=a.item();
            boolean ready=a.run()!=null;
            Color ink=item!=null?RaidFind.COLOR[RaidFind.tier(item)]:relics?c(0xf79277):
                switch(a.label().charAt(0)){case 'S'->GOLD;case 'A'->c(0xdfb6ff);case 'B'->c(0x90ceff);default->c(0x91dfc7);};
            if(!ready&&!relics)ink=alpha(ink,.67);
            var panel=cut(cx-w/2,y,w,234,16);
            fill(g,grad(y,c(0x1c2c39),234,c(0x0b1220)),panel);fill(g,alpha(ink,.055),panel);
            line(g,alpha(ink,.65),1.5f,panel);
            rect(g,ink,cx-33,y,66,3);
            if(item!=null){
                g.drawImage(art.loot(item),cx-176,y+15,100,100,null);
                String kind=a.label().startsWith("选择 ")?"免费选择":a.label().startsWith("激活 ")?"背包中":
                    item.physical?"实体 · 生效中":"临时 · 生效中";
                text(g,RaidFind.QUALITY[RaidFind.tier(item)]+"   /   "+kind,cx+46,y+37,UI,17,ink);
                text(g,item.name,cx+46,y+80,KAI,34,BONE);
                String desc=tile.size()>1&&item.code==4&&v.r.kit.spent?"本局复活已消耗":
                    tile.size()==1&&!ready?a.detail():item.desc;
                RaidText.effect(g,desc,cx,y+135,w-34,55,19,true);
                int start=tile.size()>1?1:0,count=tile.size()-start;
                for(int j=0;j<count;j++){
                    int id=tile.get(j+start);var b=v.actions.get(id);
                    String verb=b.label().split(" ",2)[0];
                    boolean active=b.run()!=null;
                    String label=switch(verb){
                        case "选择"->"选择遗物";case "封印"->active?"封印为实体":"缺少封印石";
                        case "入箱"->active?"放入保险箱":"保险箱已满";
                        case "卸下"->active?"卸至背包":"背包已满";
                        case "放弃"->"放弃遗物";default->verb;
                    };
                    v.paint.button(active?FIRST+id:-1,label,cx+(2*j-count+1)*100,y+194,182,j==0);
                }
            }else{
                String name=a.label();
                int split=name.indexOf(" · ");
                String badge=split<0?"!":name.substring(0,split);
                if(split>=0)name=name.substring(split+3);
                int x=cx-w/2+49;
                fill(g,alpha(ink,.13),poly(x,y+21,x+28,y+52,x,y+83,x-28,y+52));
                line(g,ink,1.5f,poly(x,y+21,x+28,y+52,x,y+83,x-28,y+52));
                text(g,badge,x,y+51,badge.length()>1?KAI:NUM,badge.length()>1?18:26,ink);
                text(g,name,cx+29,y+52,KAI,name.length()>9?21:26,ink);
                RaidText.effect(g,a.detail(),cx,y+121,w-38,80,18,true);
                v.paint.button(ready?FIRST+index:-1,ready?(relics?"紧急撤离":"使用"):"不可用",cx,y+194,176,true);
            }
        }
        if(offer)text(g,"临时遗物只在本局生效。紫色及以上可用封印石转为实体。",720,566,UI,20,BONE);
        if(v.lastPage()>0){
            v.paint.button(v.page==0?-1:PREV,"上一页",515,682,155,false);
            text(g,(v.page+1)+" / "+(v.lastPage()+1),720,682,NUM,21,BONE);
            v.paint.button(v.page==v.lastPage()?-1:NEXT,"下一页",925,682,155,false);
        }
    }
}
