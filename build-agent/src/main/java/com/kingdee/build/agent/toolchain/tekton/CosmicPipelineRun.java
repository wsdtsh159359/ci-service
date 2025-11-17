package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;

/**
 *@author 高伟
 *@data  2022/3/10 10:41
 *@description
 **/
public interface CosmicPipelineRun {
    /**
     * 创建苍穹应用PipelineRun
     *
     * @param runId              流水线运行ID
     * @param taskId             任务ID
     * @param tkn                tekton客户端
     * @param pipelineName       pipeline名称
     * @param bizAppRunParamsDTO pipelineRun任务参数
     * @return
     */
    PipelineRun createBosAppRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);


    /**
     * 创建苍穹前端PipelineRun
     *
     * @param runId              流水线运行ID
     * @param taskId             任务ID
     * @param tkn                tekton客户端
     * @param pipelineName       pipeline名称
     * @param bizAppRunParamsDTO pipelineRun任务参数
     * @return
     */
    PipelineRun createBosClientRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);


    /**
     * 创建静态资源PipelineRun
     *
     * @param runName
     * @param runId
     * @param taskId
     * @param invokeType
     * @param tkn
     * @param pipelineName
     * @param bizAppRunParamsDTO
     * @return
     */
    PipelineRun createStaticResourceRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);


}