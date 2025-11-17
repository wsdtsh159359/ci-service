package com.kingdee.custom.task.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;
import java.util.Map;

@Data
@ApiModel(value = "任务记录详情")
@Document("custom_task_record")
public class CustomTaskRecord {

    @ApiModelProperty(value = "runId")
    @Field("runId")
    private String runId;

    @ApiModelProperty(value = "taskId")
    @Field("taskId")
    private String taskId;

    @ApiModelProperty(value = "pId")
    @Field("pId")
    private String pId;

    @ApiModelProperty(value = "任务系统参数")
    @Field("yamlCommonParams")
    private Map<String,Object> yamlCommonParams;

    @Field("pipelineInfo")
    private PipelineInfo pipelineInfo;


    @Field("depositoryInfos")
    private List<DepositoryInfos> depositoryInfos;

    @ApiModelProperty(value = "任务自定义参数")
    @Field("customParams")
    private Map<String,Object> customParams;

//    @ApiModelProperty(value = "WEBHOOK传递信息")
//    @Field("webhookInfo")
//    private WebhookInfo webhookInfo;

    @ApiModelProperty(value = "构建过程信息")
    @Field("buildProcess")
    private BuildProcess buildProcess;

    @Field("buildResult")
    @ApiModelProperty(value = "构建结果信息")
    private BuildResult buildResult;


    @ApiModelProperty(value = "task格式yaml")
    private  String yamlStr;


    @ApiModelProperty(value = "内/外网")
    private  String network;

    @ApiModelProperty(value = "任务编号")
    private  String buildNum;


    @ApiModelProperty(value = "是否返回公共参数:构建服务需要返回")
    private  String callBackCommonParams;

}
