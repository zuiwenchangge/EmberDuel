package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;
import static com.it.zuiwen.ui.RaidFind.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.ui.RaidView.*;

/** 搜索结果已提交后才开始揭晓。鼠标操作只在放手时提交。 */
final class SalvageView {
    static final int SKIP=540,ROTATE=541,PICK=550;
    final RaidView v;
    final GamePanel ui;
    private final SalvagePaint paint;
    int pick,shown,x,y;
    long selected,flash=-5000,start;
    boolean drag,moved,turn,packed;
    private boolean scanning;
    private int ox,oy,downX,downY;
    private String message="";
    SalvageView(RaidView v,Art art){this.v=v;ui=v.ui;paint=new SalvagePaint(this,art);}
    void drawGrid(Graphics2D g){paint.drawGrid(g);}
    void drawSearch(Graphics2D g){paint.drawSearch(g);}
    int cap(boolean safe){return safe?v.r.safeSize:v.r.bagSize;}
    int columns(boolean safe){return RaidGrid.columns(cap(safe));}
    List<RaidItem> contents(boolean safe){return safe?v.r.safe:v.r.bag;}
    boolean grid(){return v.inventory&&v.group.equals("整理")&&v.r!=null&&v.r.active;}
    boolean room(){return v.r!=null&&v.r.active&&!v.inventory&&v.r.route.searching();}
    boolean scanning(){return scanning;}
    void clear(){scanning=drag=false;pick=shown=0;selected=0;message="";flash=-5000;}
    RaidItem selectedItem(){
        for(var list:List.of(v.r.bag,v.r.safe))for(var item:list)if(item.id==selected)return item;
        return null;
    }
    void sync(){
        drag=false;message="";
        if(!v.r.active){clear();return;}
        packed=RaidGrid.arrange(v.r,false);
        if(selectedItem()==null){
            var list=v.r.bag.isEmpty()?v.r.safe:v.r.bag;
            selected=list.isEmpty()?0:list.get(0).id;
        }
        if(!room()||v.r.route.remaining()==0){
            pick=shown=0;scanning=false;flash=-5000;
        }else{
            pick=Math.min(pick,v.r.route.remaining()-1);
            if(!scanning)shown=v.r.route.remaining();
        }
    }
    String hint(){
        if(!message.isBlank())return message;
        if(v.inventory&&v.group.equals("遗物"))return "激活 "+v.r.kit.worn.size()+"/6    ·    背包封印石 "+v.r.bag.stream().filter(i->i.kind.equals("relicSeal")).count()+"    ·    紫色及以上可封印，实体遗物入箱后暂停效果，阵亡保留";
        if(v.inventory&&v.group.equals("探索牌"))return "使用探索牌不消耗区域回合    ·    书架可补充次数    ·    按 P 返回";
        if(!v.inventory&&v.r.kit.clock>=0)return v.r.route.warning();
        if(grid())return packed?"拖拽移动或交换同形物品   ·   R 旋转   ·   放入保险箱后无法使用":"旧行囊缺少连续空间，请在背包页移出部分物品";
        if(!v.inventory&&v.r.route.zone!=null&&!room())return "K 遗物  ·  P 探索牌  ·  移动和侦察 1 回合，决斗 2 回合  ·  第 11 回合起威胁上升，超过 30 回合每步失去 3 生命";
        if(room()&&v.r.route.zone!=null)return "区域回合 "+v.r.route.zone.turn+" / 30    ·    整理与拾取不消耗回合";
        if(room())return "免费搜索剩余 "+v.r.route.freeSearches()+" 次    ·    "+(v.r.route.bonusSearch()?"本局可免一次超额威胁":"额外搜索 +5 威胁")+"    ·    强开另加 15 威胁";
        return v.r.note;
    }
    void begin(){
        scanning=true;shown=pick=0;start=ui.clock;flash=-5000;
        if(ui.reduced)skip();
        else ui.sound.play(Sound.Cue.SEARCH);
    }
    int length(int n){
        int len=0;
        for(int i=0;i<n;i++)len+=tier(v.r.route.find(i))>=4?960:580;
        return v.r.city.has(2,v.r.map)?len*95/100:len;
    }
    private void reveal(){
        if(shown==0||tier(v.r.route.find(shown))>tier(v.r.route.find(pick)))pick=shown;
        shown++;flash=ui.clock;
    }
    void tick(){
        if(!scanning||!room())return;
        if(ui.reduced){skip();return;}
        if(ui.clock-start>=length(shown+1)){
            reveal();
            ui.sound.play(cue(tier(v.r.route.find(shown-1))));
            if(shown==v.r.route.remaining()){scanning=false;v.refresh();}
            else ui.sound.play(Sound.Cue.SEARCH);
        }
    }
    void skip(){
        if(!scanning)return;
        while(shown<v.r.route.remaining())reveal();
        scanning=false;
        ui.sound.play(cue(tier(v.r.route.find(pick))));
        v.refresh();
    }
    boolean handle(int id){
        if(room()&&id>=PICK&&id<PICK+shown){
            pick=id-PICK;flash=-5000;v.refresh();ui.sound.play(Sound.Cue.PICK);return true;
        }
        if(grid()&&id==ROTATE){rotate();return true;}
        return false;
    }
    Rectangle cell(boolean safe,int pos){
        int cols=columns(safe),rows=cap(safe)/cols;
        int size=safe?78:Math.min(116,Math.min(480/cols,396/rows));
        return new Rectangle((safe?704:317)-cols*size/2+pos%cols*size,443-rows*size/2+pos/cols*size,size,size);
    }
    int locate(boolean safe,int x,int y){
        for(int i=0;i<cap(safe);i++)if(cell(safe,i).contains(x,y))return i;
        return -1;
    }
    Rectangle bounds(boolean safe,RaidItem i){
        var rc=cell(safe,i.cell-1);
        int cols=RaidGrid.w(i.size,i.turned);
        rc.width*=cols;rc.height*=i.size/cols;return rc;
    }
    void rotate(){
        var item=selectedItem();
        if(item==null||ui.busy||v.guide||v.pending!=null)return;
        if(item.size==1||item.size==4){message="这件物品是正方形，无需旋转";ui.repaint();return;}
        if(drag){turn=!turn;ox=oy=0;moved=true;ui.repaint();return;}
        boolean safe=v.r.safe.contains(item);
        if(RaidGrid.place(v.r,item.id,safe,item.cell-1,!item.turned,false))v.move(item.id,safe,item.cell-1,!item.turned);
        else{message="当前位置无法旋转。拖拽时按 R 可改变方向。";ui.repaint();}
    }
    boolean pointer(int type,int px,int py){
        if(!grid()||v.deckOpen||v.guide||v.pending!=null||ui.busy||!packed)return false;
        x=px;y=py;
        if(type==MouseEvent.MOUSE_PRESSED){
            for(boolean safe:new boolean[]{false,true}){
                int idx=locate(safe,x,y);
                if(idx<0)continue;
                RaidItem item=RaidGrid.at(contents(safe),cap(safe),idx);
                if(item==null)return true;
                selected=item.id;v.refresh();
                turn=item.turned;drag=true;moved=false;downX=x;downY=y;
                ox=(idx-item.cell+1)%columns(safe);oy=(idx-item.cell+1)/columns(safe);
                return true;
            }
            return false;
        }
        if(!drag)return false;
        if(Math.abs(px-downX)+Math.abs(py-downY)>5)moved=true;
        if(type==MouseEvent.MOUSE_RELEASED){
            drag=false;
            if(moved){
                boolean safe=locate(true,x,y)>=0;
                int pos=drop(safe);
                if(RaidGrid.place(v.r,selected,safe,pos,turn,false))v.move(selected,safe,pos,turn);
                else message="无法放在这里。请检查空位、形状和保险箱限制。";
            }
        }
        ui.repaint();return true;
    }
    int drop(boolean safe){
        int target=locate(safe,x,y),cols=columns(safe);
        if(target<0||target%cols<ox||target/cols<oy)return -1;
        return target-ox-oy*cols;
    }
}
