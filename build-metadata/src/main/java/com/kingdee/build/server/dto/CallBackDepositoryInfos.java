package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class CallBackDepositoryInfos {
    @ApiModelProperty(value = "源码地址")
    private String url;

    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "commiId")
    private String commitId;

    @ApiModelProperty(value = "类型:tag/branch")
    private String runType;


}
