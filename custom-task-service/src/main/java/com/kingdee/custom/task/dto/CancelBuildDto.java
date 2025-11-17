package com.kingdee.custom.task.dto;


import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "取消构建DTO")
public class CancelBuildDto {

    private String runId;
    private String taskId;
    private String pId;
    private String runName;
    private String appName;
    private String branch;
    private String buildNum;
    private Boolean sendLog=true;
    private String network;
}
