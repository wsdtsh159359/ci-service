package com.kingdee.build.agent.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel
public class BizBosExtRunParamsDTO {

    @ApiModelProperty(value = "构建开始时间")
    private  String buildTime;
    @ApiModelProperty(value = "触发人名称")
    private  String triggerName;
    @ApiModelProperty(value = "触发人电话")
    private  String triggerPhone;
    @ApiModelProperty(value = "制品地址")
    private  String artifactoryUrl;
    @ApiModelProperty(value = "当天日志地址")
    private  String currentDayLogUrl;
    @ApiModelProperty(value = "历史日志地址")
    private  String historyLogUrl;
    @ApiModelProperty(value = "使用的构建镜像版本号")
    private  String buildImageVersion;
    @ApiModelProperty(value = "脚本地址")
    private  String scriptUrl;
    @ApiModelProperty(value = "脚本分支")
    private  String  scriptBranch;
    @ApiModelProperty(value = "云名称")
    private  String cloudName;
    @ApiModelProperty(value = "应用名称")
    private  List<String> appName;
    @ApiModelProperty(value = "代码分支名称")
    private  String branchName;
    @ApiModelProperty(value = "构建编号")
    private  String buildNum;

    @ApiModelProperty(value = "制品库标识")
    private  String jfrogKey;

    @ApiModelProperty(value = "依赖特性目录名称")
    private  String dependcyFeatureName;


    @ApiModelProperty(value = "苍穹/星瀚制品类型options")
    private  CosmicBuildArtifactsOptions cosmicBuildArtifactsOptions;



}
