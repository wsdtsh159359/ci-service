package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.agent.dto.BizBosExtRunParamsDTO;
import com.kingdee.build.agent.vo.DataResult;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;


/**
*@author 高伟
*@data  2022/3/10 10:41
*@description
**/
public interface ConstallationPipelineRun {

    /**
     * 创建业务标准应用PipelineRun
     * @param  runId 流水线运行ID
     * @param  taskId 任务ID
     * @param tkn tekton客户端
     * @param pipelineName pipeline名称
     * @param bizAppRunParamsDTO pipelineRun任务参数
     * @return
     */
    PipelineRun createBizAppRun(String runName,String runId,String taskId,String invokeType,TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO);



    /**
     * 创建星空旗舰冒烟容器
     * @param runName
     * @param tkn
     * @param pipelineName
     * @return
     */
    PipelineRun createXkqjSmokeContainer(String runName,TektonClient tkn,String pipelineName,String cloudName,String appName);

    /**
     * 创建业务biz-bos-ext应用PipelineRun
     * @param runName
     * @param runId
     * @param taskId
     * @param tkn
     * @param pipelineName
     * @param bizBosExtRunParamsDTO
     * @return
     */
    PipelineRun createBizBosExtRun(String runName, String runId,String invokeType, String taskId, TektonClient tkn, String pipelineName, BizBosExtRunParamsDTO bizBosExtRunParamsDTO);

    /**
     * 上传历史开发依赖
     * @param patchVersion 补丁版本
     * @return
     */
    PipelineRun uploadHistoryDependency(String patchVersion,TektonClient tkn);


}
