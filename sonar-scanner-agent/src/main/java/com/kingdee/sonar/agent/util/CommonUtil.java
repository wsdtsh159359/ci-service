package com.kingdee.sonar.agent.util;

public class CommonUtil {





    public static boolean isStartCspScan(String branchName){
        return branchName.equalsIgnoreCase("release")||branchName.startsWith("stable_");
    }

    public static boolean isOpenStarsCspScan(String branchName){
        return branchName.equalsIgnoreCase("master");
    }

}
