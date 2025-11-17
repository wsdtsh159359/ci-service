package com.kingdee.custom.task.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "构建结果VO")
public class BuildResultVO {


    @ApiModelProperty(value = "代码最新提交记录ID")
    private String commitId;

    @ApiModelProperty(value = "构建详情地址")
    private String buildDetailUrl;


    @ApiModelProperty(value = "构建制品地址")
    private String buildArtifactoryUrl;

    @ApiModelProperty(value = "构建日志")
    private String buildLog;

}
