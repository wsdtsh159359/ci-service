package com.kingdee.build.server.util;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPObject;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.kingdee.build.server.constant.ArtifactTypeEnum;
import com.kingdee.build.server.constant.QacConstant;
import com.kingdee.build.server.constant.UrlContextConstant;
import com.kingdee.build.server.dao.CosmicBuildRecordDAO;
import com.kingdee.build.server.dao.DevopsCallbackDAO;
import com.kingdee.build.server.dto.AppTokenRequest;
import com.kingdee.build.server.dto.CosmicBuildRecord;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.dto.artifact.ArtMetaListDTO;
import com.kingdee.build.server.dto.artifact.HasPassedQacDTO;
import com.kingdee.build.server.dto.artifact.MetaQacDTO;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.util.httputil.CosmicHttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ArtifactsUtil {


    @Value(value = "${cosmic.serverUrl}")
    private String cosmicServerUrl;

    @Value(value = "${cosmic.appId}")
    private String appId;

    @Value(value = "${cosmic.user}")
    private String user;

    @Value(value = "${cosmic.accountId}")
    private String accountId;

    @Value(value = "${cosmic.appKey}")
    private String appKey;


    @Resource
    private BuildAgentFeign buildAgentFeign;

    @Value(value ="${stars.qac.patch}")
    private String patchQac;

    /**
     * 上传星辰制品信息到Devops追溯系统
     */
    public void uploadStarsArtifactsInfoToTrace(DevopsStartParamsDTO devopsStartParamsDTO,JsonObject commonParams) throws Exception {
        AppTokenRequest appTokenRequest = new AppTokenRequest();
        appTokenRequest.setAppId(appId);
        appTokenRequest.setUser(user);
        appTokenRequest.setAccountId(accountId);
        appTokenRequest.setAppKey(appKey);
        log.info("开始准备上传追溯服务:");
        String requestUrl=new StringBuilder().append(cosmicServerUrl).append(UrlContextConstant.UPLOAD_DEVOPS_TRACE).toString();
        JsonElement jsonElement=commonParams.get("artifactList");
        String runId=devopsStartParamsDTO.getRunId();
        String taskId=devopsStartParamsDTO.getTaskId();
        JsonObject sourceInfo=commonParams.get("sourceInfo").getAsJsonObject();
        if(sourceInfo!=null){
            String version=sourceInfo.get("version").getAsString();
            if(version!=null&&jsonElement!=null){
                JsonArray jsonArray=jsonElement.getAsJsonArray();
                List<MetaQacDTO> list=new ArrayList<>();
                MetaQacDTO dto;
                JsonObject artifact;
                String type;
                for (JsonElement jsobObj: jsonArray) {
                    artifact=jsobObj.getAsJsonObject();
                    dto=new MetaQacDTO();
                    type=artifact.get("type").getAsString();
                    dto.setType(type);
                    dto.setArtMetaId(getArtMetaId(type,version,runId,taskId));
                    dto.setArtMetaList(getArtMetaList());
                    list.add(dto);
                }
                Map<String,List<MetaQacDTO>> metaQacList=new HashMap<>();
                metaQacList.put("metaQacList",list);
                String json=new Gson().toJson(metaQacList);
                log.info("要上传追溯服务的json数据:");
                log.info(json);
                String result= CosmicHttpClientUtil.summaryPost(requestUrl, appTokenRequest,json);
                JsonObject jsonObject=new Gson().fromJson(result,JsonObject.class);
                if(jsonObject!=null) {
                    JsonElement success = jsonObject.get("success");
                    if (success != null) {
                        boolean status = jsonObject.get("success").getAsBoolean();
                        if (status) {
                            String msg = new StringBuilder().append(StrUtils.getLogSuccessHead()).append("上传追溯服务成功!\n").append("任务结束\n").toString();
                            sendMessAge(runId,taskId,msg);
                        } else {
                            String msg = new StringBuilder().append(StrUtils.getLogErrorHead()).append("上传追溯服务失败!\n").append(StrUtils.getLogErrorHead()).append("返回结果:").append(jsonObject.toString()).append("\n").append(StrUtils.getLogErrorHead()).append("任务结束\n").toString();
                            buildAgentFeign.sendErrLog(runId, taskId, msg);
                            throw new RuntimeException("质量门禁未通过！");
                        }
                    } else {
                        log.error("追溯服务API接口返回未知json格式数据！");
                        String unknownMsg = new StringBuilder().append(StrUtils.getLogErrorHead()).append("追溯服务API接口返回未知json格式数据!\n").append(jsonObject.toString()).append("\n").append(StrUtils.getLogErrorHead()).append("任务结束\n").toString();
                        buildAgentFeign.sendErrLog(runId, taskId, unknownMsg);
                         throw new RuntimeException("追溯服务API接口返回未知json格式数据！");
                    }
                }

            }else{
                String msg=new StringBuilder().append(StrUtils.getLogErrorHead()).append("当前应用查找不到制品信息!\n").append(StrUtils.getLogErrorHead()).append("\n").append(StrUtils.getLogErrorHead()).append("任务结束\n").toString();
                sendMessAge(runId,taskId,msg);
                throw new RuntimeException(msg);
            }
        }


    }

    private List<ArtMetaListDTO> getArtMetaList() {
        List<ArtMetaListDTO> list=new ArrayList<>();
        ArtMetaListDTO dto=new ArtMetaListDTO();
        dto.setMetaKey(patchQac);
        dto.setMetaValue(QacConstant.META_VALUE);
        dto.setMetaDesc(QacConstant.META_DESC);
        list.add(dto);
        return list;

    }

    private String getArtMetaId(String type,String version,String runId,String taskId){
        String artMetaId="";
        if(ArtifactTypeEnum.DM.getType().equalsIgnoreCase(type)){
            String[] versinArray=version.split("\\.");
            if(versinArray.length!=3){
                sendMessAge(runId,taskId,"当前制品version不符合规范:"+version);
                throw  new RuntimeException("当前制品version不符合规范");
            }
            String dmZip=versinArray[0]+"-dm-1.x";
            artMetaId=new StringBuilder().append(dmZip).append(".").append(versinArray[1]).append(".").append(versinArray[2]).toString();
        }else{
            artMetaId=version;
        }
        return  artMetaId;

    }

    private void sendMessAge(String runId,String taskId,String msg){
        buildAgentFeign.sendErrLog(runId,taskId,msg);
    }

    public static void main(String[] args) {
        JSONObject artMeta=new JSONObject();
        artMeta.put("metaKey","qac_cp_xp_003");
        artMeta.put("metaValue","pass");
        artMeta.put("metaDesc","制品质量门禁通过");
        List<JSONObject> artMetaList=new ArrayList<>();
        artMetaList.add(artMeta);
        JSONObject metaQacList=new JSONObject();
        metaQacList.put("artMetaId","drp-bbc.patch.20221116151831986");
        metaQacList.put("type","image");
        metaQacList.put("artMetaList",artMetaList);
        System.out.println(metaQacList.toJSONString());



    }


    public boolean queryArtifactsHasPassedQac(String runId, String taskId, HasPassedQacDTO hasPassedQacDTO)throws Exception{
        boolean hasPassed = false;
        AppTokenRequest appTokenRequest = new AppTokenRequest();
        appTokenRequest.setAppId(appId);
        appTokenRequest.setUser(user);
        appTokenRequest.setAccountId(accountId);
        appTokenRequest.setAppKey(appKey);
        log.info("开始请求质量门禁，查询制品是否已通过:");
        String requestUrl=new StringBuilder().append(cosmicServerUrl).append(UrlContextConstant.QUERY_HAS_PASSED_ARTIFACTS).toString();
        Map<String,String> map=new HashMap<>();
        map.put("checkPointNumber",hasPassedQacDTO.getCheckPointNumber());
        map.put("productNumber",hasPassedQacDTO.getProductNumber());
        map.put("moduleName",hasPassedQacDTO.getModuleName());
        map.put("branchName",hasPassedQacDTO.getBranchName());
        map.put("commitId",hasPassedQacDTO.getCommitId());
        map.put("buildNo",hasPassedQacDTO.getBuildNo());
        String json=new Gson().toJson(map);
        String result= CosmicHttpClientUtil.summaryPost(requestUrl, appTokenRequest,json);
        JsonObject jsonObject=new Gson().fromJson(result,JsonObject.class);
        if(jsonObject!=null){
            JsonElement jsonElement=jsonObject.get("success");
            if(jsonElement!=null){
                boolean status=jsonObject.get("success").getAsBoolean();
                if(status){
                    //记录异常请求信息
                    JsonObject data=jsonObject.get("data").getAsJsonObject();
                    if(data!=null){
                        String resultInfo=data.get("result").getAsString();
                        if(QacConstant.HAS_PASSED.equals(resultInfo)){
                            hasPassed=true;
                        }
                    }
                }else{
                    log.error("质量门禁未通过！");
                    String msg=new StringBuilder().append(StrUtils.getLogErrorHead()).append("质量门禁未通过!\n").append(StrUtils.getLogErrorHead()).append("返回结果:").append(jsonObject.toString()).append("\n").append(StrUtils.getLogErrorHead()).append("任务结束\n").toString();
                    buildAgentFeign.sendErrLog(runId,taskId,msg);
//                    throw new RuntimeException("质量门禁未通过！");
                }
            }else{
                log.error("质量门禁API接口返回未知json格式数据！");
                String unknownMsg=new StringBuilder().append(StrUtils.getLogErrorHead()).append("质量门禁API接口返回未知json格式数据!\n").append(StrUtils.getLogErrorHead()).append("任务结束\n").toString();
                buildAgentFeign.sendErrLog(runId,taskId,unknownMsg);
//                throw new RuntimeException("质量门禁API接口返回未知json格式数据！");
            }
        }else{
            log.error("请求质量门禁API接口异常，没有正常返回json数据！");
            String exceptionMsg=new StringBuilder().append(StrUtils.getLogErrorHead()).append("请求质量门禁API接口异常，没有正常返回json数据，请手动重试下，谢谢！如果还有问题，请咨询当天devops值班人！\n ").append(StrUtils.getLogErrorHead()).append("任务结束\n").toString();
            buildAgentFeign.sendErrLog(runId,taskId,exceptionMsg);
//            throw new RuntimeException("请求质量门禁API接口异常，没有正常返回json数据！");
        }
        return hasPassed;
    }

}
