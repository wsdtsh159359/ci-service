package com.kingdee.build.server.dto;
import com.google.gson.Gson;
import com.kingdee.build.server.dto.CosmicBuildArtifactsOptions;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "任务传递参数")
@Data
public class TaskParams {

    @ApiModelProperty(value = "打包类型:all/app/dm")
    private String  packageType;

    @ApiModelProperty(value = "是否需要单元测试打包")
    private Boolean includeUnittest;

    @ApiModelProperty(value = "是否需要Demo打包")
    private Boolean includeDemo;

    @ApiModelProperty(value = "webapp打包")
    private String  webappScope;

    @ApiModelProperty(value = "所属领域名称")
    private String domainName;

    @ApiModelProperty(value = "hotfix构建版本号")
    private String hotfixVersion;

    @ApiModelProperty(value = "构建类型")
    private String buildType;

}
