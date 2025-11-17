package com.kingdee.build.agent.dto;


import com.kingdee.build.agent.dto.stars.ArtMetaDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Tekton 任务参数DTO
 */
@Data
@ApiModel(value = "精斗云业务应用Tekton运行参数DTO")
public class JdyAppRunParamsDTO extends BizAppRunParamsDTO {


    @ApiModelProperty(value = "模块名称")
    private String moduleName;

    @ApiModelProperty(value = "dockerfile")
    private String dockerFileName;

    @ApiModelProperty(value = "codePath")
    private String codePath;

    @ApiModelProperty(value = "imageTagName")
    private String imageTagName;

    @ApiModelProperty(value = "buildScriptPath")
    private String buildScriptPath;

    @ApiModelProperty(value = "是否制作镜像")
    private String isBuildImage;

}
