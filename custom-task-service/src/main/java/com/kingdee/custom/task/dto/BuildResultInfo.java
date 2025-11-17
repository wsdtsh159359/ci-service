package com.kingdee.custom.task.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "构建结果信息")
public class BuildResultInfo {

    @ApiModelProperty(value = "构建状态")
    private Integer state;

    @ApiModelProperty(value = "构建失败的task名称")
    private String taskName;

    @ApiModelProperty(value = "构建失败的类型")
    private Integer failType;

    @ApiModelProperty(value = "构建失败的原因")
    private String reason;

    @ApiModelProperty(value = "制品地址")
    private String artifactoryUrl;

    @ApiModelProperty(value = "触发人名称")
    private String triggerName;

    @ApiModelProperty(value = "触发人电话")
    private String phone;

    @ApiModelProperty(value = "源码库地址")
    private String scmUrl;
    ;
    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "当天日志地址")
    private String currentDayLogUrl;

    @ApiModelProperty(value = "构建制品详情")
    private List<BuildArtifacts> artifactList;

    @ApiModelProperty(value = "源码包地址")
    private String codeSourceUrl;

    @ApiModelProperty(value = "单元测试源码包地址")
    private String unittestSourceUrl;

    @ApiModelProperty(value = "代码提交id")
    private String commitId;

    @ApiModelProperty(value = "代码提交时间")
    private String commitDate;

    @ApiModelProperty(value = "代码提交人邮箱")
    private String email;

    @ApiModelProperty(value = "代码提交人名称")
    private String authorName;

    //@ApiModelProperty(value = "回调源码库信息（多应用打包时使用）")
    //private List<CallBackDepositoryInfos> callBackDepositoryInfosList;

    @ApiModelProperty(value = "调用类型")
    private String invokeType = "devopsPipeline";

    @ApiModelProperty(value = "成功后是否发送消息通知")
    private Boolean isSuccessSend=true;

    @ApiModelProperty(value = "logUrl")
    private String logUrl;

    @ApiModelProperty(value = "resultUrl")
    private String resultUrl;

    @ApiModelProperty(value = "detailList")
    private List<DetailListDTO> detailList;

}
