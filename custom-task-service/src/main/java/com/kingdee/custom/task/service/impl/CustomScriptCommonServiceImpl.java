package com.kingdee.custom.task.service.impl;

import com.kingdee.custom.task.dao.CustomTaskRecordDAO;
import com.kingdee.custom.task.dto.BuildProcess;
import com.kingdee.custom.task.dto.BuildResult;
import com.kingdee.custom.task.dto.CustomTaskRecord;
import com.kingdee.custom.task.dto.custom.CustomPipelineRunDTO;
import com.kingdee.custom.task.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class CustomScriptCommonServiceImpl extends AbstractCommonService {

    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Value(value = "${build.isTestEnv}")
    private boolean isTestEnv;

    @Resource
    CustomTaskRecordDAO customTaskRecordDao;

    public void createCustomTaskRecord(CustomPipelineRunDTO customPipelineRunDTO,String pipelineRunName){
        if(customPipelineRunDTO==null){
           return;
        }
        CustomTaskRecord record = new CustomTaskRecord();
        String runId =customPipelineRunDTO.getRunId();
        String taskId=  customPipelineRunDTO.getTaskId();
        record.setRunId(runId);
        record.setTaskId(taskId);
        record.setPId(customPipelineRunDTO.getPId());
        record.setNetwork(customPipelineRunDTO.getNetwork());
        record.setBuildNum(customPipelineRunDTO.getBuildNum());
        record.setYamlStr(customPipelineRunDTO.getTaskYaml());
        record.setCustomParams(customPipelineRunDTO.getCustomParams());
        record.setYamlCommonParams(customPipelineRunDTO.getYamlCommonParams());
        record.setPipelineInfo(customPipelineRunDTO.getPipelineInfo());
        record.setDepositoryInfos(customPipelineRunDTO.getDepositoryInfos());
        BuildProcess process = new BuildProcess();
        process.setStartTime(DateUtil.nowTimeMillis());
        process.setPipelineRunName(pipelineRunName);
        record.setBuildProcess(process);
        BuildResult result = new BuildResult();
        result.setState(0);
        record.setBuildResult(result);
        CustomTaskRecord history = customTaskRecordDao.findByOptions(runId, taskId);
        if (history != null) {
            customTaskRecordDao.remove(runId,taskId);
        }
        customTaskRecordDao.save(record);
    }

}
