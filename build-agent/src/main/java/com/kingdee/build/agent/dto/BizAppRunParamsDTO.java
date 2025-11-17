package com.kingdee.build.agent.dto;


import com.kingdee.build.agent.dto.stars.ArtMetaDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Tekton 任务参数DTO
 */
@Data
@ApiModel(value = "苍穹星瀚业务应用Tekton运行参数DTO")
public class BizAppRunParamsDTO {


    @ApiModelProperty(value = "产品编码")
    private String productNum;
    @ApiModelProperty(value = "构建类型:build/review")
    private String buildType;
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
    private  String appName;
    @ApiModelProperty(value = "sql版本")
    private  String sqlBuildVersion;
    @ApiModelProperty(value = "代码分支名称")
    private  String branchName;

    @ApiModelProperty(value = "代码tag名称")
    private  String tagName;

    private ArtMetaDTO artMetaDTO;

    @ApiModelProperty(value = "代码分支类型")
    private  String branchType;
    @ApiModelProperty(value = "代码库地址")
    private  String scmUrl;
    @ApiModelProperty(value = "构建编号")
    private  String buildNum;
    @ApiModelProperty(value = "制品库标识")
    private  String jfrogKey;
    @ApiModelProperty(value = "依赖下载类型")
    private  String dlType;
    @ApiModelProperty(value = "依赖特性目录名称")
    private  String dependcyFeatureName;
    @ApiModelProperty(value = "苍穹/星瀚制品类型options")
    private  CosmicBuildArtifactsOptions cosmicBuildArtifactsOptions;
    @ApiModelProperty(value = "源码包地址")
    private String codeSourceUrl;
    @ApiModelProperty(value = "单元测试源码包地址")
    private  String unittestSourceUrl;
    @ApiModelProperty(value = "上传路径")
    private String sourcePath;
    @ApiModelProperty(value = "更新构建过程地址")
    private String updateProcessUrl;
    @ApiModelProperty(value = "更新构建结果地址")
    private String updateResultUrl;
    @ApiModelProperty(value = "更新构建制品信息")
    private String updateArtifactsUrl;

    @ApiModelProperty(value = "mvn项目profile环境变量")
    private String mvnEnv;

    @ApiModelProperty(value = "jdk版本")
    private String jdkVersion;

    @ApiModelProperty(value = "目标分支")
    private String targetBranch;

    @ApiModelProperty(value = "应用所属领域标识")
    private String domainCode;

}
