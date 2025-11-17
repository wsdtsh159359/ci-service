package com.kingdee.build.kubefed.agent.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class BizBosExtParamsDTO {

    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "所属领域名称")
    private String domainName;

    @ApiModelProperty(value = "云名称")
    private String cloudName;

    @ApiModelProperty(value = "应用名称")
    private List<String> appName;

    @ApiModelProperty(value = "仓库名称")
    private List<String> scmUrls;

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
    private String invokeType;
}
