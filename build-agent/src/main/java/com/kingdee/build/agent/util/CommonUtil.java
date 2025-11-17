package com.kingdee.build.agent.util;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;

public class CommonUtil {





    public static boolean isStartCspScan(String branchName){
        return branchName.equalsIgnoreCase("release")||branchName.startsWith("stable_");
    }

    public static boolean isOpenStarsCspScan(String branchName,String branchType){
        if(branchType.equals("branch")){
            return branchName.startsWith("asr-");
        }else{
            return true;
        }
    }

    public static String getRunName(String key){
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(3).toLowerCase();
        String runName = new StringBuilder()
                .append(key)
                .append("-")
                .append("run")
                .append("-")
                .append(firstRandomStr)
                .append("-")
                .append(secondRandomStr)
                .toString();
        return runName;
    }

    public static String getVersionByBranchName(String branchName){
        if(StringUtils.isEmpty(branchName)){
            return "";
        }
        String[] branchArr = branchName.split("_");
        if(branchArr.length>1){
            return branchArr[1];
        }
        return "";
    }
}
