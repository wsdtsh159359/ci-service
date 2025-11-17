package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.dto.MavenMutiProjectParamsDTO;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;


/**
*@author 高伟
*@data  2022/3/10 10:41
*@description
**/
public interface MavenPipelineRunInterface {

    /**
     * 创建maven多模块项目PipelinesRun
     * @param tkn tekton客户端
     * @param pipelineName pipeline名称
     * @param mavenMutiProjectParamsDTO pipelineRun任务参数
     * @return
     */
    PipelineRun createMavenMutiProjectRun(TektonClient tkn, String pipelineName, MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO);


}
