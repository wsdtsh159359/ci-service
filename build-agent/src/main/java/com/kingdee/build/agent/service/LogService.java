package com.kingdee.build.agent.service;


import java.io.IOException;
import java.net.URISyntaxException;

/**
 *@author 高伟
 *@data  2021/3/24 10:26
 *@description 构建日志Service
 **/
public interface LogService {

    /**
     * 查询tekton构建日志
     * @param namespace 命名空间
     * @param podName pod名称
     * @param containerName 容器名称
     * @return
     */
    String queryBuildLog(String namespace,String podName,String containerName)throws Exception;

    /**
     * 打印日志到文件
     * @param pipelineRunName
     * @return
     */
    void sendLogByWebSocket(String pipelineName,String pipelineRunName,String runId,String wsURI)throws Exception;


    void sendCustomLogByWebSocket(String taskRunName,String runId,String wsUR)throws Exception;

    /**
     * 分支不符合规范
     * @param log
     */
    void sendErrLog(String runId,String taskId,String log)throws Exception;

    void sendInfoLog(String runId,String taskId,String log)throws Exception;

    void testLogService() throws URISyntaxException, IOException;
}