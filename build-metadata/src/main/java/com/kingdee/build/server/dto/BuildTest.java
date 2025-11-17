package com.kingdee.build.server.dto;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;

import java.util.*;

public class BuildTest {



    public static Set<DevopsStartParamsDTO> getDevopsStartParamsDTOS(){
        Set<DevopsStartParamsDTO> list=new LinkedHashSet<>();
        //1.供应商协同项目组
        Set<DevopsStartParamsDTO> fullBuildApps=getFullBuildApps();
        list.addAll(fullBuildApps);
        //2.供应链中台
//        Set<DevopsStartParamsDTO> gylzt=getGYLZT();
//        list.addAll(gylzt);

        return list;
    }

    private static String[] full_build_urls=new String[]{
            "http://gitlab.kingdee.com/mpscmm/msmob.git",
            "http://gitlab.kingdee.com/scm/mobpur.git",
            "http://gitlab.kingdee.com/scm/mobsp.git",
            "http://gitlab.kingdee.com/scmc/mobim.git",
            "http://gitlab.kingdee.com/mpscmm/mscommon.git",
            "http://gitlab.kingdee.com/mpscmm/mscommon.git",
            "http://gitlab.kingdee.com/mpscmm/msisv.git",
            "http://gitlab.kingdee.com/scmc/ism.git",
            "http://gitlab.kingdee.com/scmc/sbs.git",
            "http://gitlab.kingdee.com/scmc/sdkscmc.git",
            "http://gitlab.kingdee.com/scm/adm.git",
            "http://gitlab.kingdee.com/scm/common.git",
            "http://gitlab.kingdee.com/scm/ent.git",
            "http://gitlab.kingdee.com/scm/mal.git",
            "http://gitlab.kingdee.com/scm/pbd.git",
            "http://gitlab.kingdee.com/scm/pds.git",
            "http://gitlab.kingdee.com/scm/pmm.git",
            "http://gitlab.kingdee.com/scm/pur.git",
            "http://gitlab.kingdee.com/scm/quo.git",
            "http://gitlab.kingdee.com/scm/scc.git",
            "http://gitlab.kingdee.com/scm/scp.git",
            "http://gitlab.kingdee.com/scm/sou.git",
            "http://gitlab.kingdee.com/scm/src.git",
            "http://gitlab.kingdee.com/scm/srm.git",
            "http://gitlab.kingdee.com/scm/tnd.git",
            "http://gitlab.kingdee.com/scmc/mobsm.git"
    };

    public static void main(String[] args) {
        System.out.println(full_build_urls.length);
    }

    private static LinkedHashSet<DevopsStartParamsDTO> getFullBuildApps(){
        LinkedHashSet<DevopsStartParamsDTO> list=new LinkedHashSet<>();
        DevopsStartParamsDTO appName;
        for (String url:full_build_urls){
            String[] a=url.split("/");
            String moduleName=new StringBuilder(a[a.length-2]).append("-").append(StringUtils.substringBefore(a[a.length-1], ".git")).toString();
            appName=new DevopsStartParamsDTO();
            appName.setRunId(RandomStringUtils.randomAlphanumeric(12));
            appName.setTaskId("5");
            appName.setPid(RandomStringUtils.randomAlphanumeric(5));
            appName.setPipelineInfo(getPipelineInfo(moduleName));
            appName.setDepositoryInfos(getDepositoryInfos(url,"patch"));
            appName.setWebhookInfo(new WebhookInfo("gaowei",null,null,null,null,"17704060953"));
            appName.setCommonParams(new Object());
            appName.setCustomParams(getCustom("all","all",true,true));
            appName.setInvokeType("devopsPipeline");
            list.add(appName);
        }
        return list;
    }







    private static LinkedHashSet<DevopsStartParamsDTO> getGYLZT(){
        LinkedHashSet<DevopsStartParamsDTO> list=new LinkedHashSet<>();
        DevopsStartParamsDTO esc_myir=new DevopsStartParamsDTO();
        esc_myir.setRunId(RandomStringUtils.randomAlphanumeric(12));
        esc_myir.setTaskId("5");
        esc_myir.setPid(RandomStringUtils.randomAlphanumeric(5));
        esc_myir.setPipelineInfo(getPipelineInfo("esc-myir"));
        esc_myir.setDepositoryInfos(getDepositoryInfos("http://gitlab.kingdee.com/esc/myir.git","patch"));
        esc_myir.setWebhookInfo(new WebhookInfo("gaowei",null,null,null,null,"17704060953"));
        esc_myir.setCommonParams(new Object());
        esc_myir.setCustomParams(getCustom("datamodel","all",false,false));
        esc_myir.setInvokeType("devopsPipeline");
        list.add(esc_myir);
        return list;
    }






    private static Map<String,Object> getCustom(String packageType, String unittestPackageType, boolean includeUnittest, boolean includeDemo){
        Map<String,Object> map=new HashMap<>();
        map.put("packageType",packageType);
        map.put("unittestPackageType",unittestPackageType);
        map.put("includeUnittest",includeUnittest);
        map.put("includeDemo",includeDemo);
        map.put("webappScope","");
        map.put("domainName","scm");
        map.put("hotfixVersion","");
        return map;
    }

    private static ArrayList<DepositoryInfos> getDepositoryInfos(String url, String branch){
        ArrayList<DepositoryInfos> list=new ArrayList<>();
        DepositoryInfos info=new DepositoryInfos();
        info.setUrl(url);
        info.setBranchName(branch);
        list.add(info);
        return list;
    }

    private static PipelineInfo getPipelineInfo(String appName){
        PipelineInfo pipelineInfo= new PipelineInfo();
        pipelineInfo.setAppName(appName);
        pipelineInfo.setProductCode("asdasd");
        pipelineInfo.setProductName("asdasd");
        pipelineInfo.setProjectName(appName);
        pipelineInfo.setProjectCode("sadg");
        pipelineInfo.setDomainCode("scm");
        pipelineInfo.setAppBranchType("patch");
        return pipelineInfo;
    }


}
