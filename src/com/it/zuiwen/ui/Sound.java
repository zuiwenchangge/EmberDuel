package com.it.zuiwen.ui;

import javax.sound.sampled.*;
import java.util.ArrayList;
import java.util.Random;
import static java.lang.Math.*;

/** 同一套合成音效供实时声卡与离屏录像使用。所有音色都与对局随机数独立。 */
final class Sound {
    static final int RATE=24000;
    enum Cue {
        PICK(.13), PLAY(.17), AIR(.18), CUT(.52), CRUSH(.69), HURT(.45), DOUBLE(.56),
        FIRE(.68), GUARD(.56), HEAL(.78), FOOD(.57), DEAL(.72), WIN(1.55), LOSE(1.65), TOLL(3.3), CHIMES(3.3), ECLIPSE(3.3),
        SEARCH(.46), DISCOVER(.23), GILDED(1.1), MYTH(1.45), PRISM(1.85);
        final float[] samples;
        Cue(double seconds) {
            samples=new float[(int)(seconds*RATE)];
        }
    }
    private static final double TAU=2*PI;
    private static double bell(double t,double hz,double decay) {
        if(t<0)return 0;
        double p=TAU*hz*t;
        return (sin(p)+.38*sin(p*2.007)+.11*sin(p*3.98))*min(1,t*480)*exp(-t*decay);
    }
    private static double thump(double t,double hz) {
        if(t<0)return 0;
        return sin(TAU*(hz*t+2.8*(1-exp(-t*67))))*exp(-t*11);
    }
    private static void synth(Cue cue) {
        Random rng=new Random(119+cue.ordinal());
        double low=0,prev=0;
        for(int i=0;i<cue.samples.length;i++) {
            double t=i/(double)RATE;
            double noise=rng.nextDouble()*2-1;
            low+=.17*(noise-low);
            double snap=noise-prev;
            prev=noise;
            double click=snap*exp(-t*97);
            double clang=bell(t,918,12)+.42*bell(t,1324,14);
            double v=switch(cue) {
                case SEARCH -> .36*low*exp(-t*6)+.25*noise*exp(-abs(t-.25)*26)+.15*thump(t,165);
                case DISCOVER -> .13*bell(t,784,22)+.09*bell(t-.045,1046,23);
                case GILDED -> .16*bell(t,659,5)+.15*bell(t-.105,988,5)+.14*bell(t-.21,1319,4);
                case MYTH -> .32*thump(t,53)+.20*bell(t,293,4)+.13*bell(t-.17,880,3)+.15*bell(t-.36,1175,3);
                case PRISM -> .13*(bell(t,523,3)+bell(t-.1,659,3)+bell(t-.2,784,3)+bell(t-.3,1047,3)
                        +bell(t-.4,1319,3)+bell(t-.5,1568,3)+bell(t-.66,2093,3));
                case PICK -> .08*click+.07*bell(t,1175,34)+.045*bell(t,1760,41);
                case PLAY -> .19*low*exp(-22*t)+.16*thump(t,119)+.075*bell(t,436,28);
                case AIR -> .58*low*pow(sin(PI*t/.18),2)+.046*sin(TAU*(210*t+1950*t*t))*sin(PI*t/.18);
                case CUT -> .24*click+.36*thump(t,83)+.18*clang+.47*low*exp(-t*19);
                case CRUSH -> .26*click+.5*thump(t,61)+.19*thump(t-.063,46)
                        +.17*bell(t,395,8)+.94*low*exp(-t*12)+.10*clang;
                case HURT -> .20*click+.43*thump(t,74)+.6*low*exp(-16*t)+.1*bell(t,236,16);
                case DOUBLE -> .29*(thump(t,95)+thump(t-.105,81))+.13*(clang+bell(t-.105,1240,13))
                        +.42*low*(exp(-t*26)+exp(-abs(t-.105)*35));
                case FIRE -> .44*thump(t,54)+1.04*low*exp(-t*7)+.07*noise*exp(-7*t);
                case GUARD -> .17*click+.18*clang+.16*bell(t,618,10)+.18*thump(t,113);
                case HEAL -> .15*(bell(t,587,7)+bell(t-.08,880,7)+bell(t-.17,1175,6));
                case FOOD -> .14*(bell(t,440,10)+bell(t-.09,659,9))+.26*low*exp(-30*t);
                case DEAL -> .29*thump(t,54)+.14*bell(t,220,6)+.09*bell(t-.086,330,6)
                        +.27*low*sin(PI*t/.72)*exp(-1.9*t);
                case WIN -> .14*(bell(t,294,4)+bell(t-.12,440,4)+bell(t-.24,587,4)
                        +bell(t-.36,740,4)+bell(t-.48,880,4))+.25*thump(t,69);
                case TOLL -> .23*bell(t,98,1.1)+.085*bell(t,304,1.9)+.10*bell(t-.93,147,1.4)+.13*thump(t,54);
                case CHIMES -> .14*bell(t,392,2.6)+.13*bell(t-.23,587,2.3)+.11*bell(t-.49,784,2.2)
                        +.11*bell(t-1.03,1175,2.4)+.10*low*sin(PI*t/3.3);
                case ECLIPSE -> .19*thump(t,47)+.14*thump(t-.68,51)+.17*low*exp(-t*.76)
                        +.11*sin(TAU*(78*t-6*t*t))*sin(PI*t/3.3)+.10*bell(t-.73,139,1.4);
                case LOSE -> .22*(bell(t,196,3)+bell(t-.21,147,3)+bell(t-.48,98,3))+.25*thump(t,49);
            };
            cue.samples[i]=(float)(v*min(1,(cue.samples.length-i)/420.));
        }
    }

    // 四小节的低弦与拨弦循环，接缝处保留上一小节尾音。
    private static final int BEAT=RATE/2;
    private static final float[] music=new float[BEAT*32];
    static {
        for(Cue c:Cue.values())synth(c);
        int[] roots={0,-4,-2,-5};
        int[] melody={12,-1,19,17,-1,15,-1,12, 8,-1,15,-1,20,19,-1,-1,
                      10,-1,17,22,-1,17,15,-1, 7,-1,14,-1,19,14,-1,-1};
        for(int beat=0;beat<32;beat++){
            double root=146.83*pow(2,roots[beat/8]/12.);
            double hz=146.83*pow(2,melody[beat]/12.);
            for(int i=0;i<4*BEAT;i++) {
                double t=i/(double)RATE;
                double v=beat%4==0?.043*bell(t,root/2,1.65)+.044*thump(t,51):0;
                if(melody[beat]>=0)v+=.032*bell(t,hz,3.8)+.009*bell(t-.32,hz,4);
                music[(beat*BEAT+i)%music.length]+=v*min(1,(2-t)*5);
            }
        }
    }
    private static final class Voice {
        final float[] samples;
        int cursor;
        Voice(Cue cue){samples=cue.samples;}
    }
    private final ArrayList<Voice> active=new ArrayList<>();
    private int beat;
    private double volume;
    boolean effects=true,musicOn=true;
    volatile boolean unavailable;
    private boolean battle;
    synchronized void battle(boolean on){battle=on;}
    synchronized void toggleEffects(){effects=!effects;if(!effects)active.clear();}
    synchronized void toggleMusic(){musicOn=!musicOn;}
    synchronized void play(Cue cue) {
        if(!effects||unavailable)return;
        if(active.size()>=12)active.remove(0);
        active.add(new Voice(cue));
    }
    synchronized void stopScene(){
        active.removeIf(v->v.samples==Cue.TOLL.samples||v.samples==Cue.CHIMES.samples||v.samples==Cue.ECLIPSE.samples);
    }
    synchronized void mix(byte[] pcm) {
        for(int i=0;i<pcm.length;i+=2) {
            volume+=((battle&&musicOn?1:0)-volume)*.0018;
            double sample=0;
            if(volume>.0001) {
                sample=volume*music[beat++];
                if(beat==music.length)beat=0;
            }
            for(int j=active.size()-1;j>=0;j--){
                Voice v=active.get(j);
                sample+=v.samples[v.cursor++];
                if(v.cursor==v.samples.length)active.remove(j);
            }
            int s=(int)(29000*tanh(sample));
            pcm[i]=(byte)s;pcm[i+1]=(byte)(s>>8);
        }
    }
    private volatile boolean running;
    void start() {
        if(running)return;
        running=true;
        Thread thread=new Thread(()->{
            AudioFormat format=new AudioFormat(RATE,16,1,true,false);
            try(SourceDataLine line=AudioSystem.getSourceDataLine(format)) {
                line.open(format,RATE/12);
                line.start();
                byte[] pcm=new byte[480];
                while(running) {
                    mix(pcm);
                    line.write(pcm,0,pcm.length);
                }
            } catch(LineUnavailableException|RuntimeException ex) {
                unavailable=true; // 无声卡时继续游戏
            } finally {running=false;}
        },"EmberDuel audio");
        thread.setDaemon(true);
        thread.start();
    }
    void stop(){running=false;}
}
