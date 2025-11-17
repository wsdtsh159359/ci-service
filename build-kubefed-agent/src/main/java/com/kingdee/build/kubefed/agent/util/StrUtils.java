package com.kingdee.build.kubefed.agent.util;

public class StrUtils {

    /**
     * 获取日志头标准字符串
     * @param runId
     * @return
     */
    public static String getLogHead(){
       return new StringBuilder().append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]").toString();
    }

    public static String getLogErrorHead(){
        return new StringBuilder().append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[ERROR").append("]").toString();
    }


    public static String getLogSuccessHead(){
        return new StringBuilder().append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[SUCCESS").append("]").toString();
    }
}
