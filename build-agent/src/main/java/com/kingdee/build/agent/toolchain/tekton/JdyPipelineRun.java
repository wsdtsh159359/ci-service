package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.dto.JdyAppRunParamsDTO;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;

public interface JdyPipelineRun {



    /**
     * 创建星辰业务应用PipelineRun
     * @param  runId 流水线运行ID
     * @param  taskId 任务ID
     * @param tkn tekton客户端
     * @param pipelineName pipeline名称
     * @param jdyAppRunParamsDTO pipelineRun任务参数
     * @return
     */
    PipelineRun createAppBuildRun(String runName, String runId, String taskId, TektonClient tkn, String pipelineName, JdyAppRunParamsDTO jdyAppRunParamsDTO);

    PipelineRun createFrontBuildRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, JdyAppRunParamsDTO jdyAppRunParamsDTO);

}
