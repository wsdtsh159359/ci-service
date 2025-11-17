package com.kingdee.build.kubefed.agent.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
*@author 高伟
*@data  2021/3/30 15:51
*@description 构建结果VO
**/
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
