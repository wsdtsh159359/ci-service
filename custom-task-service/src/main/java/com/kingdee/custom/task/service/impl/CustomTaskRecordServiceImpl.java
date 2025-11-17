package com.kingdee.custom.task.service.impl;

import com.kingdee.custom.task.constant.CommonConstant;
import com.kingdee.custom.task.dao.CustomTaskRecordDAO;
import com.kingdee.custom.task.dto.*;
import com.kingdee.custom.task.service.CustomScriptService;
import com.kingdee.custom.task.service.CustomTaskRecordService;
import com.kingdee.custom.task.util.CommonUtil;
import com.kingdee.custom.task.util.DateUtil;
import com.kingdee.custom.task.vo.DataResult;
import com.kingdee.custom.task.vo.DataResultBuild;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 高伟
 * @data 2022/4/13 10:30
 * @description
 **/
@Service
@Slf4j
public class CustomTaskRecordServiceImpl implements CustomTaskRecordService {

    @Resource
    private CustomTaskRecordDAO customTaskRecordDAO;


//    @Value(value = "${build.image.cosmic}")
//    private String cosmic;
//
    @Value(value = "${tekton.debug}")
    private String debug;

    @Resource
    CustomScriptService customScriptService;
    @Resource
    CommonUtil commonUtil;


    @Override
    public DataResult updateResultInfo(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo)  {
        CustomTaskRecord record = customTaskRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            String msg = "没有任务记录信息，无法更新任务结果！";
            log.error(msg);
            return DataResultBuild.fail(msg);
        } else {
            BuildProcess buildProcess =record.getBuildProcess();
            BuildResult buildResult = record.getBuildResult();
            if ((buildProcess != null && StringUtils.isNotEmpty(buildProcess.getBuildNum()))  || (buildResult != null && buildResult.getArtifactList() != null)) {
                return updateBuildResultInfo(runId, taskId,state,buildResultInfo);
            }else {
                return updateTaskResultInfo(runId, taskId, state);
            }
        }
    }

    @Override
    public DataResult updateTaskResultInfo(String runId, String taskId, Integer state)  {
        CustomTaskRecord record = customTaskRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("没有构建记录信息，无法更新构建结果！");
        } else {
            customTaskRecordDAO.updateTaskResultState(runId, taskId, state);
            try {
                CustomTaskRecord newrecord = customTaskRecordDAO.findByOptions(runId, taskId);
                callbackDevopsPipeline(newrecord, state);
            }catch (Exception e){
                log.info("回调Devops平台接口异常");
            }
            //删除运行成功的Pipeline流水线
            if("false".equals(debug)) {
                deletePipelineRun(record);
            }
        }
        return DataResultBuild.success();
    }
    @Override
    public DataResult updateBuildResultInfo(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo)  {
        CustomTaskRecord record = customTaskRecordDAO.findByOptions(runId, taskId);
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
            //TaskParams tParams= record.getTaskParams();
            //if(tParams!=null){
            if (state!=3) {
            //if (state!=3  ||!"build".equalsIgnoreCase(tParams.getBuildType())) {
                buildResultInfo.setArtifactoryUrl("");
                buildResultInfo.setUnittestSourceUrl("");
            }
            //}
            buildResultInfo.setCommitId(record.getBuildProcess().getCommitId());
            //更新构建结果信息
            customTaskRecordDAO.updateBuildResult(runId, taskId, state, buildResultInfo, endTime, seconds);

            //回调devops pipeline流程引擎API接口
            if ("devopsPipeline".equalsIgnoreCase(buildResultInfo.getInvokeType())) {
                log.info("开始回调Pipeline");
                log.info("runId:"+runId);
                log.info("taskId:"+taskId);
                CustomTaskRecord resultRecord = customTaskRecordDAO.findByOptions(runId, taskId);
                try {
                    buildCallbackDevopsPipeline(resultRecord, buildResultInfo);
                }catch (Exception e){
                    log.info("回调Devops平台接口异常");
                }
            }else{
                log.info("当前非pipeline调用，不回调");
            }
            //删除运行成功的Pipeline流水线
            if("false".equals(debug)) {
                deletePipelineRun(record);
            }
        }
        return DataResultBuild.success();
    }

    @Override
    public DataResult updateBuildArtifactsInfo(String runId, String taskId, BuildResultInfo buildResultInfo) {
        CustomTaskRecord record = customTaskRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            String message = "没有构建记录信息，无法更新构建制品信息！";
            log.error(message);
            return DataResultBuild.fail(message);
        } else {
            customTaskRecordDAO.updateBuildArtifacts(runId, taskId, buildResultInfo);
            return DataResultBuild.success();
        }
    }

    private void deletePipelineRun(CustomTaskRecord record) {
        CancelBuildDto dto = new CancelBuildDto();
        dto.setRunId(record.getRunId());
        dto.setTaskId(record.getTaskId());
        dto.setNetwork(record.getNetwork());
        dto.setRunName( record.getBuildProcess().getPipelineRunName());
        dto.setSendLog(false);
        try{
            customScriptService.deletePipelineRun(dto);
        }catch (Exception e){
            log.error("删除流水线失败："+e.getMessage());
        }
    }

    public void buildCallbackDevopsPipeline(CustomTaskRecord record, BuildResultInfo buildResultInfo) throws Exception {
        BuildDevopsCallbackDTO devopsCallbackDTO = new BuildDevopsCallbackDTO();
        devopsCallbackDTO.setRunId(record.getRunId());
        devopsCallbackDTO.setTaskId(record.getTaskId());
        devopsCallbackDTO.setPid(record.getPId());
        CommonParams commonParams = create(record, buildResultInfo);
        devopsCallbackDTO.setCommonParams(commonParams);
        devopsCallbackDTO.setState(record.getBuildResult().getState());
        commonUtil.invokeBuildPipelineCallback(devopsCallbackDTO);

    }

    public void callbackDevopsPipeline(CustomTaskRecord record,Integer state) throws Exception {
        DevopsCallbackDTO devopsCallbackDTO = new DevopsCallbackDTO();
        devopsCallbackDTO.setRunId(record.getRunId());
        devopsCallbackDTO.setTaskId(record.getTaskId());
        devopsCallbackDTO.setPid(record.getPId());
        devopsCallbackDTO.setState(state);
        BuildResult buildResult = record.getBuildResult();
        if(buildResult!=null){
            devopsCallbackDTO.setLogUrl(buildResult.getLogUrl());
            devopsCallbackDTO.setResultUrl(buildResult.getResultUrl());
            devopsCallbackDTO.setState(state);
            devopsCallbackDTO.setReason(buildResult.getReason());
            devopsCallbackDTO.setDetailList(buildResult.getDetailList());
        }
        commonUtil.invokePipelineCallback(devopsCallbackDTO);

    }

    @Override
    public DataResult updateBuildProcessInfo(String runId, String taskId, Integer state, BuildProcess buildProcess) throws Exception {
        CustomTaskRecord record = customTaskRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("没有构建记录信息，无法更新构建过程！");
        } else {
            customTaskRecordDAO.updateBuildProcessInfo(runId, taskId, state, buildProcess);
            //回调devops pipeline返回流水线运行状态
            if ("devopsPipeline".equalsIgnoreCase(buildProcess.getInvokeType())) {
                CustomTaskRecord newRecord = customTaskRecordDAO.findByOptions(runId, taskId);
                callbackDevopsPipeline(newRecord,state);
            }
            return DataResultBuild.success();
        }
    }


//
//
//
//    @Override
//    public DataResult<List<RecordSummaryVO>> groupQueryByAppName(String appName) {
//        List<RecordSummaryVO> vo = cosmicBuildRecordDAO.queryGroupByAppName(appName);
//        return DataResultBuild.success(vo);
//    }
//


//
//
    private CommonParams create(CustomTaskRecord record, BuildResultInfo buildResultInfo) {
        CommonParams commonParams = new CommonParams();
        PipelineInfo pipelineInfo = record.getPipelineInfo();
        String appNameStr ="";
        if(pipelineInfo!=null){
            appNameStr=pipelineInfo.getAppName();
            String appName=appNameStr.split("-",2)[1];
            commonParams.setAppName(appName);
        }
        String BranchName=record.getDepositoryInfos().get(0).getBranchName();
        String buildNum=record.getBuildProcess().getBuildNum();
        SourceInfo sourceInfo = new SourceInfo();
        sourceInfo.setImage("");
        sourceInfo.setBuildNum(buildNum);
        sourceInfo.setUnittestSourceUrl(record.getBuildResult().getUnittestSourceUrl());
        sourceInfo.setCodeSourceUrl(record.getBuildResult().getCodeSourceUrl());
        sourceInfo.setBranch(BranchName);
        String version = new StringBuilder().append(appNameStr)
                .append(".")
                .append(BranchName)
                .append(".")
                .append(buildNum)
                .toString();
        sourceInfo.setVersion(version);
        commonParams.setSourceInfo(sourceInfo);
        List<BuildArtifacts> list = record.getBuildResult().getArtifactList();
        if(list==null||list.size()==0){
            list=buildResultInfo.getArtifactList();
        }
        commonParams.setArtifactList(list);
        if(buildResultInfo!=null){
            String url = record.getDepositoryInfos().get(0).getUrl();
            String branchName = record.getDepositoryInfos().get(0).getBranchName();
            String runType = record.getDepositoryInfos().get(0).getRunType();
            commonParams.setDepositoryInfos(createCosmicBizAppDepositoryInfo(url,branchName,buildResultInfo.getCommitId(),runType));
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
//
//    public static void main(String[] args) {
//        DevopsCallbackDTO devopsCallbackDTO = new DevopsCallbackDTO();
//        devopsCallbackDTO.setTaskId("1");
//        Gson gson=new Gson();
//        String jsonStr=gson.toJson(devopsCallbackDTO,DevopsCallbackDTO.class);
//        JsonObject jsonObject=gson.fromJson(jsonStr,JsonObject.class);
//        System.out.println(jsonObject);
//    }


}
