package com.kingdee.custom.task.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "源码仓库信息")
public class DepositoryInfos {

    @ApiModelProperty(value = "源码地址")
    private String url;

    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "commitID")
    private String commitId;

    @ApiModelProperty(value = "类型:tag/branch")
    private String runType;
}
