package com.it.zuiwen.ui;

import java.awt.*;
import java.util.ArrayList;
import static com.it.zuiwen.ui.Ink.*;

/** 根据可用宽高排版中文效果。保留数值和单位，优先在分句处换行。 */
final class RaidText {
    private RaidText(){}
    private static boolean punctuation(char c){return "，。、；：！）".indexOf(c)>=0;}
    private static boolean number(char c){return Character.isDigit(c)||c=='%';}

    static java.util.List<String> wrap(String s,FontMetrics fm,int width){
        var lines=new ArrayList<String>();
        int start=0;
        while(start<s.length()){
            int end=start,split=start,length=0;
            while(end<s.length()&&(length+=fm.charWidth(s.charAt(end)))<=width){
                if(punctuation(s.charAt(end)))split=end+1;
                end++;
            }
            if(end<s.length()){
                if(split-start>=(end-start)*.6)end=split;
                while(end>start+1&&(punctuation(s.charAt(end))||number(s.charAt(end-1))))end--;
            }
            end=Math.max(end,start+1);
            lines.add(s.substring(start,end));
            start=end;
        }
        return lines;
    }
    static void effect(Graphics2D g,String s,int x,int centerY,int width,int height,int size,boolean centered){
        while(true){
            var fm=g.getFontMetrics(font(UI,size));
            var lines=wrap(s,fm,width);
            int step=size+3;
            if(lines.size()*step<=height||size==12){
                int y=centerY-(lines.size()-1)*step/2;
                for(String line:lines){
                    text(g,line,centered?x:x+fm.stringWidth(line)/2,y,UI,size,BONE);
                    y+=step;
                }
                return;
            }
            size--;
        }
    }
}
