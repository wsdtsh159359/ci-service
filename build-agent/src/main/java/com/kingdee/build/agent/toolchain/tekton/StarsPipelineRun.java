package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;

public interface StarsPipelineRun {



    /**
     * 创建星辰业务应用PipelineRun
     * @param  runId 流水线运行ID
     * @param  taskId 任务ID
     * @param tkn tekton客户端
     * @param pipelineName pipeline名称
     * @param bizAppRunParamsDTO pipelineRun任务参数
     * @return
     */
    PipelineRun createAppBuildRun(String runName, String runId, String taskId, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);


    /**
     * 创建星辰前端应用PipelineRun
     * @param runName
     * @param runId
     * @param taskId
     * @param invokeType
     * @param tkn
     * @param pipelineName
     * @param bizAppRunParamsDTO
     * @return
     */
    PipelineRun createFrontBuildRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);
}
