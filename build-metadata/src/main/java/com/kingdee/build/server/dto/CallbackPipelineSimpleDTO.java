package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CallbackPipelineSimpleDTO {

    private String runId;
    private String taskId;

    @ApiModelProperty(value = "流水线运行状态")
    private String aggregateTasksStatus;
}
