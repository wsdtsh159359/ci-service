package com.kingdee.build.server.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.kingdee.build.server.dao.CosmicBuildRecordDAO;
import com.kingdee.build.server.dao.DevopsCallbackDAO;
import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.feign.BuildKubefedAgentFeign;
import com.kingdee.build.server.service.BuildRecordService;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.util.DateUtil;
import com.kingdee.build.server.util.httputil.CosmicHttpClientUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import com.kingdee.build.server.vo.RecordSummaryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author 高伟
 * @data 2022/4/13 10:30
 * @description
 **/
@Service
@Slf4j
public class BuildRecordServiceImpl implements BuildRecordService {

    @Resource
    private CosmicBuildRecordDAO cosmicBuildRecordDAO;



    @Resource
    private CommonUtil commonUtil;

    @Value(value = "${build.image.cosmic}")
    private String cosmic;

    @Value(value = "${tekton.debug}")
    private String debug;

    @Resource
    private BuildAgentFeign buildAgentFeign;
    @Resource
    private BuildKubefedAgentFeign buildKubefedAgentFeign;

    @Override
    public DataResult updateResultInfo(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo)  {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("没有构建记录信息，无法更新构建结果！");
        } else {
            Long startTime = record.getBuildProcess().getStartTime();
            if (startTime == null) {
                startTime = record.getBuildProcess().getStartTime();
            }
            Long endTime = record.getBuildProcess().getEndTime();
            if (endTime == null) {
                endTime = DateUtil.nowTimeMillis();
            }
            Integer seconds = record.getBuildProcess().getBuildTotalTime();
            if (seconds == null) {
                seconds = Math.round(endTime - startTime) / 1000;
            }
            if(buildResultInfo==null){
                throw new RuntimeException("构建结果信息为空，无法发送回调请求！");
            }
            //构建状态不为成功或者构建类型不为build，置空制品信息
            TaskParams tParams= record.getTaskParams();
            if(tParams!=null){
                if (state!=3||!"build".equalsIgnoreCase(tParams.getBuildType())) {
                        buildResultInfo.setArtifactoryUrl("");
                        buildResultInfo.setUnittestSourceUrl("");
                }
            }
            buildResultInfo.setCommitId(record.getBuildProcess().getCommitId());
            //更新构建结果信息
            cosmicBuildRecordDAO.updateBuildResult(runId, taskId, state, buildResultInfo, endTime, seconds);
            //发送消息通知
            if(buildResultInfo.getIsSuccessSend()){
                if(buildResultInfo.getScmUrl().contains("biz-bos-ext")){
                    try {
                        commonUtil.sendMsg(state, buildResultInfo);
                    }catch (UnsupportedEncodingException e){
                        throw  new RuntimeException("调用云之家消息接口异常");
                    }
                }
            }
            //回调devops pipeline流程引擎API接口
            if ("devopsPipeline".equalsIgnoreCase(buildResultInfo.getInvokeType())) {
                log.info("开始回调Pipeline");
                log.info("runId:"+runId);
                log.info("taskId:"+taskId);
                CosmicBuildRecord resultRecord = cosmicBuildRecordDAO.findByOptions(runId, taskId);
                try {
                    callbackDevopsPipeline(resultRecord, buildResultInfo);
                }catch (Exception e){
                    throw  new RuntimeException("回调Devops平台接口异常");
                }
            }else{
                log.info("当前非pipeline调用，不回调");
            }
            //删除运行成功的Pipeline流水线
            if("false".equals(debug)) {
                PipelineParams pipelineParams = record.getPipelineParams();
                if (pipelineParams != null) {
                    String productCode = record.getPipelineParams().getProductCode();
                    if ("XKQJB".equalsIgnoreCase(productCode)) {
                        deleteKubeFedPipelineRun(runId, taskId);
                    } else {
                        deletePipelineRun(runId, taskId);
                    }
                }
            }
        }
        return DataResultBuild.success();
    }

    private void deletePipelineRun(String runId,String taskId) {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("查询不到构建流水线信息，无法取消!");
        } else {
            String runName = record.getBuildProcess().getBuildName();
//            Integer currentState = record.getBuildResult().getState();
            //运行中的任务
            if (runName != null ) {
                //发送取消请求，删除tekton pipeline流水线
                CancelBuildDto cancelBuildDto=new CancelBuildDto();
                cancelBuildDto.setRunId(runId);
                cancelBuildDto.setTaskId(taskId);
                cancelBuildDto.setRunName(runName);
                cancelBuildDto.setAppName(record.getPipelineParams().getAppName());
                cancelBuildDto.setBranch(record.getPipelineParams().getDepositoryInfos().get(0).getBranchName());
                cancelBuildDto.setBuildNum(record.getBuildProcess().getBuildNum());
                cancelBuildDto.setSendLog(false);
                buildAgentFeign.cancelBizAppBuildProcess(cancelBuildDto);
            }
        }
    }

    /**
     * 删除联邦流水线
     * @param runId
     * @param taskId
     */
    private void deleteKubeFedPipelineRun(String runId,String taskId) {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("查询不到构建流水线信息，无法取消!");
        } else {
            String runName = record.getBuildProcess().getBuildName();
            Integer currentState = record.getBuildResult().getState();
            //运行中的任务
            if (runName != null) {
                //发送取消请求，删除tekton pipeline运行成功的流水线
                //if(currentState==3) {
                    buildKubefedAgentFeign.delete(runName);
                //}
            }
        }
    }



    @Override
    public DataResult updateBuildProcessInfo(String runId, String taskId, Integer state, BuildProcess buildProcess) throws Exception {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("没有构建记录信息，无法更新构建过程！");
        } else {
            buildProcess.setBuildImage(cosmic);
            cosmicBuildRecordDAO.updateBuildProcessInfo(runId, taskId, state, buildProcess);
            //回调devops pipeline返回流水线运行状态
            if ("devopsPipeline".equalsIgnoreCase(buildProcess.getInvokeType())) {
                CosmicBuildRecord newRecord = cosmicBuildRecordDAO.findByOptions(runId, taskId);
                callbackDevopsPipeline(newRecord, null);
            }
            return DataResultBuild.success();
        }
    }

    @Override
    public DataResult updateBuildArtifactsInfo(String runId, String taskId, BuildArtifactsInfo buildArtifactsInfo) {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("没有构建记录信息，无法更新构建制品信息！");
        } else {
            cosmicBuildRecordDAO.updateBuildArtifacts(runId, taskId, buildArtifactsInfo);
            return DataResultBuild.success();
        }
    }



    @Override
    public DataResult<List<RecordSummaryVO>> groupQueryByAppName(String appName) {
        List<RecordSummaryVO> vo = cosmicBuildRecordDAO.queryGroupByAppName(appName);
        return DataResultBuild.success(vo);
    }

    @Override
    public DataResult updateJdk17CompileResultInfo(String runId, String taskId, Integer state) throws Exception{
        DevopsCallbackDTO devopsCallbackDTO = new DevopsCallbackDTO();
        devopsCallbackDTO.setRunId(runId);
        devopsCallbackDTO.setTaskId(taskId);
        devopsCallbackDTO.setState(String.valueOf(state));
        commonUtil.invokePipelineCallback(devopsCallbackDTO);
        //删除运行成功的Pipeline流水线
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if("false".equals(debug)) {
            PipelineParams pipelineParams = record.getPipelineParams();
            if (pipelineParams != null) {
                String productCode = record.getPipelineParams().getProductCode();
                if ("XKQJB".equalsIgnoreCase(productCode)) {
                    deleteKubeFedPipelineRun(runId, taskId);
                } else {
                    deletePipelineRun(runId, taskId);
                }
            }
        }
        return DataResultBuild.success();
    }
    public void callbackDevopsPipeline(CosmicBuildRecord record, BuildResultInfo buildResultInfo) throws Exception {

        CommonParams commonParams = create(record, buildResultInfo);
        DevopsCallbackDTO devopsCallbackDTO = new DevopsCallbackDTO();
        devopsCallbackDTO.setRunId(record.getPipelineParams().getRunId());
        devopsCallbackDTO.setTaskId(record.getPipelineParams().getTaskId());
        devopsCallbackDTO.setPid(record.getPipelineParams().getPid());
        devopsCallbackDTO.setCommonParams(commonParams);
        devopsCallbackDTO.setState(String.valueOf(record.getBuildResult().getState()));
        commonUtil.invokePipelineCallback(devopsCallbackDTO);

    }


    private CommonParams create(CosmicBuildRecord record, BuildResultInfo buildResultInfo) {
        CommonParams commonParams = new CommonParams();
        PipelineParams pipelineParams=record.getPipelineParams();
        if(pipelineParams!=null){
            String appNameStr=pipelineParams.getAppName();
            String appName=appNameStr.split("-",2)[1];
            commonParams.setAppName(appName);
        }
        SourceInfo sourceInfo = new SourceInfo();
        sourceInfo.setImage("172.17.54.12:1180/devops/build:" + record.getBuildProcess().getBuildImageVersion());
        sourceInfo.setBuildNum(record.getBuildProcess().getBuildNum());
        sourceInfo.setUnittestSourceUrl(record.getBuildResult().getUnittestSourceUrl());
        sourceInfo.setCodeSourceUrl(record.getBuildResult().getCodeSourceUrl());
        sourceInfo.setBranch(record.getPipelineParams().getDepositoryInfos().get(0).getBranchName());
        String version = new StringBuilder().append(record.getPipelineParams().getAppName())
                .append(".")
                .append(record.getPipelineParams().getDepositoryInfos().get(0).getBranchName())
                .append(".")
                .append(record.getBuildProcess().getBuildNum())
                .toString();
        sourceInfo.setVersion(version);
        commonParams.setSourceInfo(sourceInfo);
        List<BuildArtifacts> list = record.getBuildResult().getArtifactList();
        if(list==null||list.size()==0){
            list=buildResultInfo.getArtifacts();
        }
        commonParams.setArtifactList(list);
        if(buildResultInfo!=null){
            if (buildResultInfo.getCallBackDepositoryInfosList() != null) {
                //BIZ-BOS-EXT专用
                commonParams.setDepositoryInfos(buildResultInfo.getCallBackDepositoryInfosList());
            }else{
                commonParams.setDepositoryInfos(createCosmicBizAppDepositoryInfo(buildResultInfo.getScmUrl(),buildResultInfo.getBranchName(),buildResultInfo.getCommitId(),record.getPipelineParams().getDepositoryInfos().get(0).getRunType()));
            }
        }
        return commonParams;
    }

    private List<CallBackDepositoryInfos> createCosmicBizAppDepositoryInfo(String url,String branchName,String commitId,String runType){
        CallBackDepositoryInfos infos=new CallBackDepositoryInfos();
        infos.setUrl(url);
        infos.setBranchName(branchName);
        infos.setCommitId(commitId);
        infos.setRunType(runType);
        List<CallBackDepositoryInfos> list=new ArrayList<>(1);
        list.add(infos);
        return list;

    }

    public static void main(String[] args) {
        DevopsCallbackDTO devopsCallbackDTO = new DevopsCallbackDTO();
        devopsCallbackDTO.setTaskId("1");
        Gson gson=new Gson();
        String jsonStr=gson.toJson(devopsCallbackDTO,DevopsCallbackDTO.class);
        JsonObject jsonObject=gson.fromJson(jsonStr,JsonObject.class);
        System.out.println(jsonObject);
    }


}
