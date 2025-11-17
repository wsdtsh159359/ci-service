package com.kingdee.build.server.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.kingdee.build.server.constant.PipelineState;
import com.kingdee.build.server.dto.DevopsCallbackDTO;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.dto.artifact.HasPassedQacDTO;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.service.ArtifactsManagerService;
import com.kingdee.build.server.util.ArtifactsUtil;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.util.DateUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;


@Service
public class ArtifactsManagerServiceImpl implements ArtifactsManagerService {

    @Resource
    private CommonUtil commonUtil;

    @Resource
    private ArtifactsUtil artifactsUtil;

    @Value(value = "${stars.qac.patch}")
    private String starsPatchQacCheckPoint;

    @Resource
    private BuildAgentFeign buildAgentFeign;




    @Override
    public DataResult starsSuccessPatchUploadToTrace(DevopsStartParamsDTO devopsStartParamsDTO)throws Exception{
        String state= PipelineState.FAILED;
        StringBuilder base=new StringBuilder();
        base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
        String start=new StringBuilder().append(base.toString()).append(" <b>任务开始,如果有异常，请提devops工单或者联系当天值班人处理，谢谢！</b>\n")
                .append("<br/>\n")
                .append(base.toString()).append("-------")
                .append("【上传合格制品信息】-------\n")
                .toString();
        //发送PIPELINE服务开始日志
        String runId=devopsStartParamsDTO.getRunId();
        String taskId=devopsStartParamsDTO.getTaskId();
        buildAgentFeign.sendInfoLog(runId,taskId,start);
        //1:查询质量门禁，查看制品是否已经通过
        JsonObject commonParams=getDevopsStartParamsDTO(devopsStartParamsDTO);
        HasPassedQacDTO dto=generate(devopsStartParamsDTO,commonParams);
        try {
            //1:查询质量门禁，查看制品是否已经通过
            boolean hasPassed=artifactsUtil.queryArtifactsHasPassedQac(runId,taskId,dto);
            if(hasPassed){
                //2:上报追溯服务
                String endMsg="该制品通过质量门禁检查!开始执行上报追溯系统！\n ";
                buildAgentFeign.sendInfoLog(runId,taskId,endMsg);
                artifactsUtil.uploadStarsArtifactsInfoToTrace(devopsStartParamsDTO,commonParams);
            }else{
                String errMsg="该制品未通过质量门禁检查!不执行上报！\n 任务结束！";
                buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),errMsg);
            }
            state=PipelineState.SUCCESS;
        }catch (Exception e){
            String endMsg="调用devops接口异常!\n"+e.getMessage()+"\n";
            buildAgentFeign.sendInfoLog(runId,taskId,endMsg);
            throw new RuntimeException(e.getMessage());
        }finally {
            DevopsCallbackDTO devopsCallbackDTO=new DevopsCallbackDTO();
            devopsCallbackDTO.setTaskId(taskId);
            devopsCallbackDTO.setRunId(runId);
            devopsCallbackDTO.setState(state);
            commonUtil.invokePipelineCallback(devopsCallbackDTO);
        }
        return DataResultBuild.success();
    }


    @Override
    public DataResult updateLocalDev(DevopsStartParamsDTO dto) {
        //发送PIPELINE服务开始日志
        String runId=dto.getRunId();
        String taskId=dto.getTaskId();
        //1:查询质量门禁，查看制品是否已经通过
        Map<String,Object> map=dto.getCustomParams();
        String domainName=(String)map.get("domainName");
        String featureName=(String)map.get("featureName");
        return buildAgentFeign.updateLocalDev(runId,taskId,domainName,featureName);
    }

    @Override
    public DataResult<String> getCosmicVersion() throws Exception {
        String version=commonUtil.getLatestRelyCosmicVersion();
        return StringUtils.isBlank(version)?DataResultBuild.fail("获取苍穹版本信息失败"):DataResultBuild.success(version);
    }

    private HasPassedQacDTO generate(DevopsStartParamsDTO devopsStartParamsDTO, JsonObject commonParams){
        HasPassedQacDTO dto=new HasPassedQacDTO();
        dto.setCheckPointNumber(starsPatchQacCheckPoint);
        dto.setProductNumber(devopsStartParamsDTO.getPipelineInfo().getProductCode());
        dto.setModuleName(devopsStartParamsDTO.getPipelineInfo().getAppName());
        dto.setBranchName(devopsStartParamsDTO.getDepositoryInfos().get(0).getBranchName());
        dto.setBuildNo(commonParams.get("sourceInfo").getAsJsonObject().get("buildNum").getAsString());
        JsonArray depositoryInfos=commonParams.get("depositoryInfos").getAsJsonArray();
        dto.setCommitId(depositoryInfos.get(0).getAsJsonObject().get("commitId").getAsString());
        return dto;
    }

    private JsonObject getDevopsStartParamsDTO(DevopsStartParamsDTO devopsStartParamsDTO){
        Gson gson=new Gson();
        String json=gson.toJson(devopsStartParamsDTO,DevopsStartParamsDTO.class);
        JsonObject jsonObject=gson.fromJson(json,JsonObject.class);
        return jsonObject.get("commonParams").getAsJsonObject();
    }



    public static void main(String[] args) {
        System.out.println("");
    }

}
