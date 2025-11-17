package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.dto.MavenMutiProjectParamsDTO;
import com.kingdee.build.agent.service.SpringCloudBuildService;
import com.kingdee.build.agent.toolchain.tekton.MavenPipelineRunInterface;
import com.kingdee.build.agent.vo.DataResult;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service(value = "springCloudBuildService")
public class SpringCloudBuildServiceImpl implements SpringCloudBuildService {


    @Resource
    private TektonClient tektonClient;
    @Resource
    private MavenPipelineRunInterface mavenPipelineRunInterface;




    @Override
    public DataResult<PipelineRun> runMavenMutiJobPipeline(MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO) throws Exception {
        DataResult<PipelineRun> dataResult=new DataResult<>();
        PipelineRun run= mavenPipelineRunInterface.createMavenMutiProjectRun(tektonClient,"micro-service-pipeline", mavenMutiProjectParamsDTO);
        return dataResult.success(run);
    }
}
