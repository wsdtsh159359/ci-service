package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Map;

/**
*@author 高伟
*@data  2021/3/19 16:54
*@description  苍穹/星瀚标准构建参数DTO
**/
@Data
@ApiModel(value = "苍穹星瀚标准产品构建参数DTO")
public class StandardParamsDTO {

    @ApiModelProperty(value = "runId")
    private String runId;

    @ApiModelProperty(value = "taskId")
    private String taskId;

    @ApiModelProperty(value = "产品编码")
    private String productNum;

    @ApiModelProperty(value = "构建类型:build/review")
    private String buildType;

    @ApiModelProperty(value = "源码库地址")
    private String scmUrl;

    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "分支类型:分支/tag")
    private String branchType;

    @ApiModelProperty(value = "所属领域名称")
    private String domainName;

    @ApiModelProperty(value = "云名称")
    private String cloudName;

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "hotfix构建版本号")
    private String hotfixVersion;

    @ApiModelProperty(value = "苍穹/星瀚制品类型options")
    private  CosmicBuildArtifactsOptions cosmicBuildArtifactsOptions;

    @ApiModelProperty(value = "触发人(如果是webhook则取代码提交人，如果手动构建则取pipeline流水线的启动人)")
    private String triggerName;

    @ApiModelProperty(value = "提交ID")
    private String commitId;

    @ApiModelProperty(value = "提交时间")
    private String commitDate;

    @ApiModelProperty(value = "提交人email")
    private String email;

    @ApiModelProperty(value = "提交人电话")
    private String phone;

    @ApiModelProperty(value = "调用类型")
    private String invokeType="devopsPipeline";

    @ApiModelProperty(value = "更新构建过程地址")
    private String updateProcessUrl;

    @ApiModelProperty(value = "更新构建结果地址")
    private String updateResultUrl;

    @ApiModelProperty(value = "更新构建制品信息")
    private String updateArtifactsUrl;

    @ApiModelProperty(value = "扩展字段")
    private Map<String,Object> addProperties;

    @ApiModelProperty(value = "应用所属领域标识")
    private String domainCode;




}
