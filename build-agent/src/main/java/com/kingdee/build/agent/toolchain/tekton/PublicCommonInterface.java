package com.kingdee.build.agent.toolchain.tekton;

import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;

public interface PublicCommonInterface {

    PipelineRun updateLocalDev(String runName, String runId, String taskId, TektonClient tkn,String domainName,String featureName) throws Exception;


    /**
     * 紧急补丁重构镜像
     * @param patchVersion
     * @return
     */
    PipelineRun emePatchRebuildImage(String runName,String patchVersion,TektonClient tkn);
}
