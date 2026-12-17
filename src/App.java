import com.it.zuiwen.ui.GamePanel;
import com.it.zuiwen.ui.WindowMode;
import com.it.zuiwen.ui.WelcomeView;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            try{
                ImageIO.setUseCache(false);
                launch(read(WelcomeView.COVER),read("icon"),args.length==1&&"--setup".equals(args[0]));
            }catch(IOException|RuntimeException e){failed(null,e);}
        });
    }
    private static BufferedImage read(String name)throws IOException{
        try(var in=App.class.getResourceAsStream("/art/"+name+".png")){
            BufferedImage image=in==null?null:ImageIO.read(in);
            if(image==null)throw new IOException("缺少启动图片 "+name);
            return image;
        }
    }
    private static void failed(JFrame window,Throwable e){
        e.printStackTrace();
        JOptionPane.showMessageDialog(window,"游戏资源载入失败，请完整解压游戏文件后重试。","余烬之境",JOptionPane.ERROR_MESSAGE);
        if(window!=null)window.dispose();
    }
    private static void launch(BufferedImage cover,BufferedImage icon,boolean setup){
        JFrame window=new JFrame("余烬之境  3.3.1  |  贪婪与代价");
        window.setBackground(Color.BLACK);
        window.setIconImage(icon);
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        WindowMode display=new WindowMode();
        Opening opening=new Opening(cover);
        for(String key:new String[]{"F11","alt ENTER"}){
            opening.registerKeyboardAction(e->display.toggle(window),KeyStroke.getKeyStroke(key),JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
        Rectangle work=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width=Math.min(1440, Math.min(work.width-60,(work.height-90)*16/9));
        opening.setPreferredSize(new Dimension(width,width*9/16));
        window.setContentPane(opening);
        window.pack();
        window.setMinimumSize(new Dimension(Math.min(960,width),Math.min(540,width*9/16)));
        window.setLocationRelativeTo(null);

        Timer pulse=new Timer(33,e->{if(window.isActive())opening.pulse();});
        var worker=new SwingWorker<Supplier<GamePanel>,Void>(){
            @Override protected Supplier<GamePanel> doInBackground(){return GamePanel.prepare(cover,display);}
            @Override protected void done(){
                pulse.stop();
                if(isCancelled()||!window.isDisplayable())return;
                try{
                    GamePanel game=get().get();
                    window.setContentPane(game);
                    window.revalidate();
                    window.repaint();
                    game.start();
                    if(setup)game.openDatabaseSettings();
                }catch(InterruptedException e){Thread.currentThread().interrupt();failed(window,e);}
                catch(ExecutionException|RuntimeException e){failed(window,e);}
            }
        };
        window.addWindowListener(new WindowAdapter(){
            @Override public void windowClosing(WindowEvent e){
                if(window.getContentPane() instanceof GamePanel game)game.requestClose(window);
                else{
                    pulse.stop();worker.cancel(true);window.dispose();
                }
            }
        });
        display.showWindow(window);
        pulse.start();
        worker.execute();
    }

    /** 启动页沿用注册页的原画和留白位置。仅重绘右侧星盘，不虚构加载进度。 */
    static final class Opening extends JPanel {
        private final BufferedImage cover;
        private final long begin=System.nanoTime();
        Opening(BufferedImage cover){this.cover=cover;setBackground(new Color(0x101523));}
        private double scale(){return Math.min(getWidth()/1440.,getHeight()/810.);}
        void pulse(){
            double s=scale();
            repaint((int)(getWidth()*.5+274*s),(int)(getHeight()*.5-120*s),(int)(184*s),(int)(184*s));
        }
        @Override protected void paintComponent(Graphics base){
            super.paintComponent(base);
            Graphics2D g=(Graphics2D)base.create();
            double s=scale(),t=(System.nanoTime()-begin)/1e9;
            g.translate((getWidth()-1440*s)/2,(getHeight()-810*s)/2);
            g.scale(s,s);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            WelcomeView.draw(g,cover,0);
            g.translate(1086,377);
            Color gold=new Color(255,211,129);
            var halo=new Color(255,161,54,102);
            g.setPaint(new RadialGradientPaint(0,0,80,new float[]{0,1},new Color[]{halo,new Color(255,159,54,0)}));
            g.fillOval(-80,-80,160,160);
            g.setColor(halo);
            g.drawOval(-49,-49,98,98);
            g.setColor(gold);
            g.setStroke(new BasicStroke(1.6f));
            g.drawArc(-42,-42,84,84,(int)(t*82),102);
            g.drawArc(-42,-42,84,84,(int)(t*82)+180,102);
            for(int i=0;i<4;i++){
                g.fillPolygon(new int[]{-4,0,4,0},new int[]{49,60,49,41},4);
                g.rotate(Math.PI/2);
            }
            g.setColor(new Color(255,232,167));
            int r=26+(int)(5*Math.sin(t*2.8));
            g.fillPolygon(new int[]{0,5,19,5,0,-5,-19,-5},new int[]{-r,-5,0,5,r,5,0,-5},8);
            g.setFont(new Font("KaiTi",Font.BOLD,32));
            String caption="正在载入旅途…";
            g.drawString(caption,-g.getFontMetrics().stringWidth(caption)/2,130);
            g.dispose();
        }
    }
}
