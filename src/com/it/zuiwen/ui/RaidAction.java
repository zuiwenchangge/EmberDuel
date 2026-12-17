package com.it.zuiwen.ui;

/** 动作仅供当前版本的页面使用，不随存档序列化。 */
record RaidAction(String group,String label,String detail,Runnable run,boolean confirm,RaidItem item){
    // 选中的物品已有名称和品质，操作按钮只显示完整用途。
    String operation(){
        return switch(label.split(" ",2)[0]){
            case "激活"->"激活遗物";
            case "入组"->"加入牌组";
            case "穿戴"->"穿戴装备";
            case "装包"->"放入背包";
            case "入箱"->"放入保险箱";
            case "卸下"->"卸下装备";
            case "撤回"->"取消携带";
            case "出售"->"出售";
            case "投保"->"投保";
            case "退保"->"取消投保";
            case "丢弃"->"丢弃物品";
            default->label;
        };
    }
    String displayLabel(){
        int space=label.indexOf(' ');
        String op=operation();
        return space<0||op.equals(label)?label:op+"  ·  "+label.substring(space+1);
    }
    RaidAction(String group,String label,String detail,Runnable run,boolean confirm){
        this(group,label,detail,run,confirm,null);
    }
    static void bind(java.util.ArrayList<RaidAction> out,int start,RaidItem item){
        for(int i=start;i<out.size();i++){
            var a=out.get(i);
            out.set(i,new RaidAction(a.group,a.label,a.detail,a.run,a.confirm,item));
        }
    }
    RaidAction(String group,String label,String detail,Runnable run){
        this(group,label,detail,run,false);
    }
}
