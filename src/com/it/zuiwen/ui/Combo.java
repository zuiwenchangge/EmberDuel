package com.it.zuiwen.ui;

/**
 * 以第一次命中为零点。受击取已发生的那一段，飞行特效则提前对准下一次命中。
 * 出手使用连续时间，只有最后一段可以进入收招。
 */
record Combo(double elapsed,int impact,int extra) {
    static final int GAP=440;
    static Combo single(double t){return new Combo(CombatMotion.IMPACT+t,CombatMotion.IMPACT,0);}
    double since(){return elapsed-impact;}
    int segment(){return (int)Math.max(0,Math.min(since(),extra)/GAP);}
    double hitTime(){return since()-segment()*GAP;}
    boolean linking(){return since()>=0&&since()<extra;}
    boolean reverse(){return segment()%2==1;}
    int flightIndex(){return segment()+(linking()&&hitTime()>=GAP/2?1:0);}
    double flightTime(){
        return since()-flightIndex()*GAP;
    }
    double age(){return (impact+hitTime())*CombatMotion.IMPACT/impact;}
    double flightAge(){return (impact+flightTime())*CombatMotion.IMPACT/impact;}
    // 受击中的退让量在相邻两段之间连续，即使上一击被格挡也不回到起点。
    private static double carry(int hits){return hits==0?0:Math.min(.54,.24+hits*.10);}
    private static double smooth(double t){
        t=Math.max(0,Math.min(1,t));
        return t*t*(3-2*t);
    }
    double recoil(boolean blocked,boolean heavy,boolean dead){
        double t=hitTime(),from=carry(segment());
        double peak=from+(blocked?.52:1);
        double out=from+(peak-from)*smooth(t/(blocked?64:heavy?94:80));
        if(dead)return out;
        if(!linking())return out*(1-smooth((t-96)/(blocked?122:heavy?205:170)));
        double end=carry(segment()+1);
        double brace=smooth((t-(heavy?143:109))/(heavy?211:185));
        // 先沉下身体，下一击前稍微回弹，保持重心在身后。
        return out+(end+.12-out)*brace-.12*smooth((t-355)/(GAP-355));
    }
    static String pair(int total){
        return total%2==0 ? total/2+" ×2" : "×2";
    }
}
