package com.it.zuiwen.ui;

import com.it.zuiwen.db.MySqlAccounts;
import com.it.zuiwen.db.SqliteAccounts;
import com.it.zuiwen.db.SaveStore.Slot;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import static java.awt.event.KeyEvent.*;
import static com.it.zuiwen.ui.Ink.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;

/** 存档页与首次选职业页共用。只在确认之后写入预览过的旅途。 */
final class TransferView {
    static final int OPEN=125,EXIT=126,EXPORT_AUTO=127,EXPORT_MANUAL=128,IMPORT=129,CONFIRM=130;
    private static final Color INK=c(0x0b101b), JADE=c(0x8ce6c8),WARN=c(0xffaa7f);
    private final GamePanel ui;
    private boolean active,success,failed;
    private String message="";
    private Journal.Incoming incoming;

    TransferView(GamePanel ui){this.ui=ui;}
    boolean active(){return active;}
    void open(){
        if(ui.journal==null||ui.busy||ui.screen!=GamePanel.Screen.JOBS&&
                (ui.screen!=GamePanel.Screen.SAVES||ui.confirmSave||ui.readFailed))return;
        active=true;success=false;incoming=null;state("",false);
    }
    private void state(String next,boolean error){
        message=next;failed=error;
        ui.focus=-1;ui.buttons.clear();ui.repaint();
    }
    private void back(){
        if(incoming!=null){incoming=null;state("已取消导入，两个档位均未改变",false);return;}
        active=false;state("",false);
        if(success)ui.imported();
    }
    void key(int k){
        if(ui.busy)return;
        switch(k){
            case VK_ESCAPE,VK_T -> back();
            case VK_1 -> choose(EXPORT_AUTO);
            case VK_2 -> choose(EXPORT_MANUAL);
            case VK_I -> choose(IMPORT);
            case VK_Y -> choose(CONFIRM);
            case VK_ENTER,VK_SPACE -> {
                if(ui.focus>=0)choose(ui.focus);
                else if(success)back();
            }
            case VK_RIGHT,VK_DOWN,VK_TAB,VK_LEFT,VK_UP -> {
                var ids=new ArrayList<>(ui.buttons.keySet());
                if(ids.isEmpty())return;
                int i=ids.indexOf(ui.focus),step=k==VK_LEFT||k==VK_UP?-1:1;
                ui.focus=ids.get(i<0?0:Math.floorMod(i+step,ids.size()));ui.repaint();
            }
        }
    }
    void choose(int id){
        if(!active||ui.busy)return;
        if(id==EXIT){back();return;}
        if(success)return;
        if(incoming!=null){
            if(id==CONFIRM)run("正在保存旅途…",()->{incoming.confirm();return true;},ok->{
                incoming=null;success=true;
                state("导入成功   ·   打开手动档继续旅程",false);
            });
            return;
        }
        if(id==IMPORT)browse(null);
        else if(id==EXPORT_AUTO||id==EXPORT_MANUAL){
            Slot slot=id==EXPORT_AUTO?AUTO:MANUAL;
            var t=ui.journal.preview(slot);
            if(t!=null&&t.duel.hero.isAlive())browse(slot);
        }
    }
    private void browse(Slot slot){
        JFileChooser chooser=new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("余烬之境旅途文件 (*.ember)","ember"));
        chooser.setAcceptAllFileFilterUsed(false);
        if(slot!=null){
            String date=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            chooser.setSelectedFile(new File("余烬之境-"+(slot==AUTO?"自动":"手动")+"-"+date+TravelFile.EXT));
            chooser.setDialogTitle("导出旅途到新文件");
            if(chooser.showSaveDialog(ui)!=JFileChooser.APPROVE_OPTION)return;
        }else{
            chooser.setDialogTitle("选择旅途文件并预览");
            if(chooser.showOpenDialog(ui)!=JFileChooser.APPROVE_OPTION)return;
        }
        selected(slot,chooser.getSelectedFile().toPath());
    }
    void selected(Slot slot,Path file){
        if(!active||ui.busy||success||incoming!=null)return;
        if(slot==null)run("正在校验旅途文件…",()->ui.journal.prepareImport(file),preview->{
            incoming=preview;state("",false);
        });
        else run("正在导出…",()->{
            ui.journal.exportSlot(slot,file);
            return TravelFile.extension(file).getFileName().toString();
        },name->state("已导出   ·   "+name,false));
    }
    private <T> void run(String label,Callable<T> work,Consumer<T> complete){
        ui.busy=true;state(label,false);
        new SwingWorker<T,Void>(){
            protected T doInBackground()throws Exception{return work.call();}
            protected void done(){
                ui.busy=false;
                try{complete.accept(get());}
                catch(InterruptedException e){
                    Thread.currentThread().interrupt();state("操作中断，请检查档位后重试",true);
                }catch(ExecutionException e){
                    Throwable cause=e.getCause();
                    if(cause instanceof SQLException sql){
                        incoming=null;
                        state("40001".equals(sql.getSQLState())?"另一窗口更新了手动档。请返回存档页刷新后重试":
                                ui.local?SqliteAccounts.error(sql):MySqlAccounts.error(sql),true);
                    }else if(cause instanceof TravelFile.Invalid)state(cause.getMessage(),true);
                    else if(cause instanceof FileAlreadyExistsException)state("同名文件已存在，请换个文件名导出",true);
                    else state("无法读写文件，请检查文件、磁盘空间与目录权限",true);
                }
            }
        }.execute();
    }
    void draw(Graphics2D g){
        var art=ui.arena.art;
        SceneCache.draw(g,art.climb,0,0,1440,810);
        rect(g,grad(0,alpha(INK,.63),720,alpha(INK,.96)),0,0,1440,810);
        Skin.sparks(g,ui.reduced?0:ui.clock,0,1410);
        boolean preview=incoming!=null;
        Skin.heading(g,preview?"确认导入":"旅途迁移",81,1);
        Skin.ornament(g,720,133,245);
        text(g,preview?"导入到当前账号    ·    "+ui.player:"单局旅途文件    /    .ember    ·    不含账号、密码和数据库设置",720,173,UI,21,Skin.SAND);
        if(ui.busy){
            icon(g,"book",720,349,2.6,GOLD);
            text(g,message,720,439,UI,24,BONE);return;
        }
        if(preview){
            row(g,211,"待导入旅途",incoming.preview,JADE,0);
            row(g,396,"目标手动档",ui.journal.preview(MANUAL),GOLD,0);
            text(g,ui.journal.exists(MANUAL)?"确认后将覆盖原手动档，自动档保持不变":"将写入空手动档，自动档保持不变",720,599,UI,24,WARN);
            text(g,"会补录本局进度和收藏，重复导入不累加胜场。请只导入可信文件。",720,645,UI,20,Skin.SAND);
            ui.button(g,EXIT,510,727,242,"取消  [Esc]",false,true);
            ui.button(g,CONFIRM,895,727,350,"确认导入  [Y]",true,true);
        }else{
            row(g,211,"自动存档",ui.journal.preview(AUTO),GOLD,EXPORT_AUTO);
            row(g,396,"手动存档",ui.journal.preview(MANUAL),JADE,EXPORT_MANUAL);
            String note=message.isEmpty()?"选择档位导出，或从文件导入到手动档。导入前可预览和取消。":message;
            int size=22;
            while(size>16&&g.getFontMetrics(font(UI,size)).stringWidth(note)>1060)size--;
            if(note.length()>61)note=note.substring(0,54)+"…";
            text(g,note,720,613,UI,size,failed?WARN:message.isEmpty()?Skin.SAND:JADE);
            if(success){
                text(g,"主动读取手动档时，将按原有规则更新自动档。",720,652,UI,19,Skin.SAND);
                ui.button(g,EXIT,720,727,355,"查看存档  [Enter]",true,true);
            }else{
                ui.button(g,EXIT,510,713,242,"返回  [Esc]",false,true);
                ui.button(g,IMPORT,895,713,350,"导入文件  [I]",true,true);
            }
        }
    }
    private void row(Graphics2D g,int y,String label,Tower t,Color hue,int id){
        int cy=y+80;
        Shape box=cut(190,y,1060,160,15),before=g.getClip();g.clip(box);
        fill(g,INK,box);
        if(t!=null){
            g.drawImage(ui.arena.art.omens[t.region().ordinal()],190,y,745,223,null);
            rect(g,new GradientPaint(190,y,alpha(INK,.32),566,y,INK),190,y,1060,160);
            g.clip(cut(211,y+12,133,136,12));
            g.drawImage(ui.arena.art.thumbnails[t.duel.kit.job.ordinal()],211,y+12,133,136,null);
        }else icon(g,"book",279,cy,2,hue);
        g.setClip(before);
        line(g,alpha(hue,.69),1.5f,box);
        text(g,label,462,cy,KAI,28,hue);
        if(t!=null){
            var d=t.duel;
            text(g,d.kit.job.title+"    ·    "+t.region().title+"    ·    第 "+t.floor()+" 层    ·    "+d.wins+" 胜",747,cy-29,UI,20,BONE);
            text(g,SaveGame.stage(t)+"    /    生命 "+d.hero.HP+"    /    蓝量 "+d.hero.mp,747,cy+26,UI,18,Skin.SAND);
        }else{
            boolean corrupt=ui.journal.exists(id==EXPORT_AUTO?AUTO:MANUAL);
            text(g,corrupt?"档位已损坏，无法读取":"空档位",747,cy,UI,21,Skin.SAND);
        }
        if(id>0&&!success){
            boolean allowed=t!=null&&t.duel.hero.isAlive();
            ui.button(g,id,1094,cy,216,t!=null&&!allowed?"旅途已结束":id==EXPORT_AUTO?"导出  [1]":"导出  [2]",false,allowed);
        }else if(t!=null)text(g,difficulty(t),1094,cy,UI,21,hue);
    }
    private static String difficulty(Tower t){
        return "第 "+t.chapter()+" 章    ·    "+t.duel.kit.style().title+"流派";
    }
}
