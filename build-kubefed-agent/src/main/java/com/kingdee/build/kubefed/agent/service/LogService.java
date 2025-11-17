package com.kingdee.build.kubefed.agent.service;


import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.tekton.client.TektonClient;

/**
 *@author 高伟
 *@data  2021/3/24 10:26
 *@description 构建日志Service
 **/
public interface LogService {


    /**
     * 打印日志到文件
     * @param pipelineRunName
     * @return
     */
    void sendLogByWebSocket(KubernetesClient kubernetesClient, TektonClient tektonClient, String pipelineName, String pipelineRunName, String runId, String wsURI)throws Exception;

    /**
     * 分支不符合规范
     * @param log
     */
    void sendBranchNameErrLog(String runId, String taskId, String log)throws Exception;
}