package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
*@author 高伟
*@data  2022/4/11 10:43
*@description 仓库源码信息
**/
@Data
@ApiModel(value = "源码仓库信息")
public class  DepositoryInfos {

    @ApiModelProperty(value = "源码地址")
    private String url;

    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "commitID")
    private String commitId;

    @ApiModelProperty(value = "类型:tag/branch")
    private String runType;
}
