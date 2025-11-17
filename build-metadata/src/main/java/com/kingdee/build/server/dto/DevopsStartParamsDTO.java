package com.kingdee.build.server.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
*@author 高伟
*@data  2022/4/7 15:07
*@description DEVOPS平台Pipeline流程引擎启动DTO
**/
@Data
@ApiModel(value = "DEVOPS平台Pipeline流程引擎启动对象DTO")
public class DevopsStartParamsDTO {

    @ApiModelProperty(value = "流水线执行id")
    private String runId;

    @ApiModelProperty(value = "任务id")
    private String taskId;

    @ApiModelProperty(value = "流水线id")
    private String pid;

    @ApiModelProperty(value = "流水线基础信息")
    private PipelineInfo pipelineInfo;

    @ApiModelProperty(value = "源码仓库信息")
    private List<DepositoryInfos> depositoryInfos;

    @ApiModelProperty(value = "WEBHOOK传递信息")
    private WebhookInfo webhookInfo;

    @ApiModelProperty(value = "公共参数")
    private Object commonParams;

    @ApiModelProperty(value = "构建服务自定义参数")
    private Map<String,Object> customParams;

    @ApiModelProperty(value = "调用类型，默认是devops平台pipeline",hidden = true)
    private String invokeType="devopsPipeline";

}
