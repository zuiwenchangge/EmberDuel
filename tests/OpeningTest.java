import com.it.zuiwen.ui.GamePanel;
import com.it.zuiwen.ui.WindowMode;
import com.it.zuiwen.ui.WelcomeView;
import com.it.zuiwen.db.DbSettings;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** 离屏检查实际启动画面及后台资源交接。 */
public class OpeningTest {
    public static void main(String[] args)throws Exception{
        if(!DbSettings.HOME.toString().contains("local-it-"))throw new IllegalArgumentException("Use isolated test home");
        var cover=ImageIO.read(App.class.getResource("/art/"+WelcomeView.COVER+".png"));
        var frame=new BufferedImage(960,540,BufferedImage.TYPE_INT_RGB);
        SwingUtilities.invokeAndWait(()->{
            var opening=new App.Opening(cover);
            opening.setSize(frame.getWidth(),frame.getHeight());
            var canvas=frame.createGraphics();
            opening.paint(canvas);
            canvas.dispose();
        });
        if(args.length>0)ImageIO.write(frame,"png",new File(args[0]));
        var create=GamePanel.prepare(cover,new WindowMode());
        SwingUtilities.invokeAndWait(()->{
            var game=create.get();
            game.setSize(frame.getWidth(),frame.getHeight());
            game.doLayout();
            var canvas=frame.createGraphics();
            game.paint(canvas);
            canvas.dispose();
            int shown=0;
            for(var field:game.getComponents())if(field.isVisible())shown++;
            if(shown!=4)throw new AssertionError("Expected four registration fields");
        });
        System.out.println("PASS opening render, background assets and EDT registration");
    }
}
