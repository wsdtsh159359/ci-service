package com.kingdee.build.kubefed.agent.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "构建准备信息")
public class BuildPrepare {

    @ApiModelProperty(value = "构建执行任务名称")
    private String buildName;

    @ApiModelProperty(value = "构建执行模版任务名称")
    private String buildTemplateName;
}
