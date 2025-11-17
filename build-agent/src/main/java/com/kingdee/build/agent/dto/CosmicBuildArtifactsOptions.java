package com.kingdee.build.agent.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
*@author 高伟
*@data  2022/4/7 17:06
*@description 构建制品选择
**/
@Data
@ApiModel(value = "构建制品选择")
public class CosmicBuildArtifactsOptions {

    @ApiModelProperty(value = "打包类型:all/app/dm")
    private String  packageType;

    @ApiModelProperty(value = "是否需要单元测试打包")
    private Boolean includeUnittest;

    @ApiModelProperty(value = "单元测试打包类型:all/app/dm")
    private String unittestPackageType="all";

    @ApiModelProperty(value = "是否需要Demo打包")
    private Boolean includeDemo;

    @ApiModelProperty(value = "webapp打包")
    private String  webappScope;

    @ApiModelProperty(value = "星辰构建环境参数")
    private String buildEnv;


    @ApiModelProperty(value = "自定义控件所属应用名称")
    private String customControlAppName;

    @ApiModelProperty(value = "自定义控件名称")
    private String customControlName;

    @ApiModelProperty(value = "日志等级info/debug")
    private String logLevel;


}
