package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.dto.*;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.service.BuildService;
import com.kingdee.build.agent.toolchain.tekton.JdyPipelineRun;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;

@Service
@Slf4j
public class JdyBuildServiceImpl implements BuildService {
    @Resource
    private BuildServerFeign buildServerFeign;
    @Resource
    private JdyPipelineRun jdyPipelineRun;
    @Resource
    private TektonClient tektonClient;

    @Resource
    JdyBuildCommonServiceImpl jdybuildCommonServcie;

    /**
     *
     * @param runId
     * @param taskId
     * @param templateName
     * @param standardParamsDTO
     * @return
     * @throws IOException
     */
    @Override
    public DataResult<String> appBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {
        String runName =jdybuildCommonServcie.getRunName("jdy",standardParamsDTO.getCloudName(),standardParamsDTO.getAppName());
        String currentDayUrl = jdybuildCommonServcie.getCurrentDayUrl("jdy",standardParamsDTO.getCloudName(),standardParamsDTO.getAppName());
        JdyAppRunParamsDTO jdyAppRunParamsDTO = jdybuildCommonServcie.generateParamDto(standardParamsDTO,currentDayUrl);
        //更新构建记录，更改状态为准备运行
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(templateName);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        PipelineRun run = jdyPipelineRun.createAppBuildRun(runName, runId, taskId,tektonClient, templateName, jdyAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    @Override
    public DataResult<String> frontBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException{
        String runName =jdybuildCommonServcie.getRunName("jdy",standardParamsDTO.getCloudName(),standardParamsDTO.getAppName());
        String currentDayUrl = jdybuildCommonServcie.getCurrentDayUrl("jdy",standardParamsDTO.getCloudName(),standardParamsDTO.getAppName());
        JdyAppRunParamsDTO jdyAppRunParamsDTO = jdybuildCommonServcie.generateParamDto(standardParamsDTO, currentDayUrl);
        //更新构建记录，更改状态为准备运行
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(templateName);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        PipelineRun run = jdyPipelineRun.createFrontBuildRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, templateName, jdyAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

}
