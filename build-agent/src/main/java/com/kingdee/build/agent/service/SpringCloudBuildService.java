package com.kingdee.build.agent.service;


import com.kingdee.build.agent.dto.MavenMutiProjectParamsDTO;
import com.kingdee.build.agent.vo.DataResult;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;

/**
*@author 高伟
*@data  2021/3/24 10:26
*@description 构建Service
**/
public interface SpringCloudBuildService {




    /**
     * maven多模块项目应用构建Pipeline
     * @param mavenMutiProjectParamsDTO
     * @return
     */
    DataResult<PipelineRun> runMavenMutiJobPipeline(MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO)throws Exception;
}
