package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "取消流水线DTO")
public class CancelPipelineDto {

    private String pId;
    private String taskId;
    private String runId;
}
