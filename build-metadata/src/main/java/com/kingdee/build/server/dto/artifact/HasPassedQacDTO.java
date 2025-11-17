package com.kingdee.build.server.dto.artifact;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "已经通过质量么进的制品DTO")
public class HasPassedQacDTO {

    @ApiModelProperty(value = "质量门禁检查点")
    private String checkPointNumber;

    @ApiModelProperty(value = "产品编码")
    private String productNumber;

    @ApiModelProperty(value = "模块名称，示例：devops-trace")
    private String moduleName;

    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "管理的源码提交commitId")
    private String commitId;

    @ApiModelProperty(value = "构建号")
    private String buildNo;

}
