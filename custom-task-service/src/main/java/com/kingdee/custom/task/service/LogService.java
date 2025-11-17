package com.kingdee.custom.task.service;


import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.tekton.client.TektonClient;

import java.io.IOException;
import java.net.URISyntaxException;

/**
 *@author
 *@data
 *@description 构建日志Service
 **/
public interface LogService {


    //String queryBuildLog(String namespace,String podName,String containerName)throws Exception;


    //void sendLogByWebSocket(String pipelineName,String pipelineRunName,String runId,String wsURI)throws Exception;


   //void sendCustomLogByWebSocket(String pipelineName,String taskRunName,String runId,String wsUR,String nameSpace)throws Exception;

    void sendCustomLogByWebSocket(String pipelineName, String taskRunName, String runId, String wsUR, String nameSpace, TektonClient tektonClient, KubernetesClient kubernetesClient)throws Exception;


    void sendErrLog(String runId,String taskId,String log)throws Exception;

    void sendInfoLog(String runId,String taskId,String log)throws Exception;

    void testLogService() throws URISyntaxException, IOException;
}