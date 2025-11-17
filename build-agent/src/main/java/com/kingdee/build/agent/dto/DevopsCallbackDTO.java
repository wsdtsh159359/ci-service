package com.kingdee.build.agent.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @author 高伟
 * @data 2022/4/25 15:50
 * @description
 **/
@Data
@ApiModel(value = "pipeline回调接口对象")
public class DevopsCallbackDTO {

    @ApiModelProperty(value = "流水线执行id")
    private String runId;

    @ApiModelProperty(value = "任务id")
    private String taskId;

    @ApiModelProperty(value = "流水线id")
    private String pid;

    @ApiModelProperty(value = "状态")
    private String state;
}
