package com.kingdee.build.kubefed.agent.service;

import com.kingdee.build.kubefed.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.kubefed.agent.kubefed.pipelinerun.FederatedPipelineRun;
import io.fabric8.kubernetes.client.KubernetesClient;

import java.util.List;


/**
*@author 高伟
*@data  2022/3/10 10:41
*@description
**/
public interface KubeFedPipelineRun {

    /**
     * 创建业务标准应用构建PipelineRun
     * @param  runId 流水线运行ID
     * @param  taskId 任务ID
     * @param  context k8s集群上下文
     * @param masterClient k8s 主集群
     * @param workClient k8s 工作集群
     * @param pipelineName pipeline名称
     * @param bizAppRunParamsDTO pipelineRun任务参数
     * @return
     */
    FederatedPipelineRun createBizAppRun(String runName, String runId, String taskId, String invokeType, String context,KubernetesClient masterClient,KubernetesClient workClient ,String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);

    /**
     * 星空旗舰版静态资源构建
     * @param  runId 流水线运行ID
     * @param  taskId 任务ID
     * @param  context k8s集群上下文
     * @param masterClient k8s 主集群
     * @param workClient k8s 工作集群
     * @param pipelineName pipeline名称
     * @param bizAppRunParamsDTO pipelineRun任务参数
     */
    FederatedPipelineRun  createStaticResourceRun(String runName, String runId, String taskId, String invokeType, String context,KubernetesClient masterClient,KubernetesClient workClient ,String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);

    /**
     * 创建业务标准应用编译PipelineRun(专供编译期单元测试编译接口使用)
     * @param runName
     * @param runId
     * @param taskId
     * @param context
     * @param masterClient
     * @param pipelineName
     * @param bizAppRunParamsDTO
     * @return
     */
    FederatedPipelineRun createBizAppCompile(String runName, String runId, String taskId,String context,KubernetesClient masterClient,String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);


    /**
     * 清空
     * @param kubernetesClient
     */
    void deleteAllPipelineRun(KubernetesClient kubernetesClient);


    Boolean delete(KubernetesClient kubernetesClient,String runName);


    /**
     * 查询已完成的PIPELINERUN
     * @param kubernetesClient 主机群client
     * @param workClient 星空旗舰集群client
     * @return
     */
    void querySuccessedPipelineRuns(KubernetesClient kubernetesClient,KubernetesClient workClient);

    /**
     * 星空旗舰版创建冒烟云容器
     * @param context
     * @param runName
     * @param cloudName
     * @param appName
     */
    void createSmokeCloudContainer(String context,String runName,String cloudName,String appName,KubernetesClient masterClient);
}
