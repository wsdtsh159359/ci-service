package com.kingdee.build.agent.util;

import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class DmZip {

   private String     appName;
   private String     artifactoryUrl;
   private String     cloudName;
   private String     commitId;
   private String     dmMD5;
   private String     dmZipId;
   private String     dmZipName;
   private String     generateNum;
   private String     generateTime;
   private String     generateTool;
   private String     productNum;
   private String     projectName;
   private String     scmUrl;
   private String     triggerName;
   private String     uploadTime;

    public static void main(String[] args) {
        Map<String,Object> map=new HashMap<>();
        DmZip dmZip=new DmZip();
        dmZip.setAppName("1");
        dmZip.setArtifactoryUrl("1");
        dmZip.setCloudName("1");
        dmZip.setCommitId("1");
        dmZip.setDmMD5("1");
        dmZip.setDmZipId("1");
        dmZip.setDmZipName("1");
        dmZip.setGenerateNum("1");
        dmZip.setGenerateTime("1");
        dmZip.setGenerateTool("1");
        dmZip.setProductNum("1");
        dmZip.setProjectName("1");
        dmZip.setScmUrl("1");
        dmZip.setTriggerName("1");
        dmZip.setUploadTime("1");
        map.put("dmZipList",dmZip);
        boolean hasDmZipList = map.containsKey("dmZipList");
        if (hasDmZipList) {
            String key;
            Object value;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                key = entry.getKey();
                value = entry.getValue();
                switch (key) {
                    //参数为代码zip则进入代码流程
                    case "dmZipList":
                        if (value instanceof List) {
                            System.out.println("开始执行插入操作");
                        }
                        break;
                    default:
                        break;
                }
            }
            System.out.println("执行插入操作完成");
        } else {
            System.out.println("没有元数据");
        }

    }
}
