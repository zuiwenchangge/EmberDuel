package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

/** Swing 事件线程上的背景缩放缓存。按屏幕实际像素取样，文字和动画仍在目标画布上绘制。 */
final class SceneCache {
    private SceneCache(){}
    // 4K 场景也可以缓存，最大占用为堆上限的 1/16 且不超过 48 MiB。
    static final long BUDGET=Math.min(12L*1024*1024,Runtime.getRuntime().maxMemory()/64);
    private static final ArrayDeque<Scene> scenes=new ArrayDeque<>();
    private static long pixels;

    private static final class Scene {
        final WeakReference<BufferedImage> source;
        int pendingWidth,pendingHeight;
        BufferedImage frame;
        Scene(BufferedImage image){source=new WeakReference<>(image);}
        void release(){
            if(frame==null)return;
            pixels-=(long)frame.getWidth()*frame.getHeight();
            frame.flush();
            frame=null;
        }
    }
    static void clear(){
        scenes.forEach(Scene::release);
        scenes.clear();
    }
    private static Scene find(BufferedImage image){
        for(var it=scenes.iterator();it.hasNext();){
            Scene scene=it.next();
            var source=scene.source.get();
            if(source==null){
                scene.release();
                it.remove();
            }else if(source==image){
                it.remove();
                scenes.addFirst(scene);
                return scene;
            }
        }
        if(scenes.size()>=12)scenes.removeLast().release();
        var scene=new Scene(image);
        scenes.addFirst(scene);
        return scene;
    }
    private static BufferedImage scaled(BufferedImage image,int width,int height){
        Scene scene=find(image);
        boolean stable=scene.pendingWidth==width&&scene.pendingHeight==height;
        scene.pendingWidth=width;scene.pendingHeight=height;
        if(scene.frame!=null&&scene.frame.getWidth()==width&&scene.frame.getHeight()==height)return scene.frame;
        // 只缓存连续出现的尺寸，窗口拖动或短暂战斗推镜时走原始路径。
        if(!stable)return null;
        scene.release();
        long count=(long)width*height;
        while(pixels+count>BUDGET)scenes.removeLast().release();
        boolean opaque=image.getTransparency()==Transparency.OPAQUE;
        var frame=new BufferedImage(width,height,opaque?BufferedImage.TYPE_INT_RGB:BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g=frame.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image,0,0,width,height,null);
        g.dispose();
        scene.frame=frame;
        pixels+=count;
        return frame;
    }
    static void draw(Graphics2D g,BufferedImage image,int x,int y,int w,int h){
        var t=g.getTransform();
        int width=(int)Math.round(w*t.getScaleX());
        int height=(int)Math.round(h*t.getScaleY());
        if(t.getShearX()==0&&t.getShearY()==0&&width>0&&height>0&&(long)width*height<=BUDGET){
            var frame=scaled(image,width,height);
            if(frame!=null){
                int px=(int)Math.round(x*t.getScaleX()+t.getTranslateX());
                int py=(int)Math.round(y*t.getScaleY()+t.getTranslateY());
                // 缓存已按物理像素缩放，含 HiDPI。只平移到整数像素，避免重复双线性过滤。
                Graphics2D target=(Graphics2D)g.create();
                target.setTransform(new AffineTransform());
                target.drawImage(frame,px,py,null);
                target.dispose();
                return;
            }
        }
        g.drawImage(image,x,y,w,h,null);
    }
}
