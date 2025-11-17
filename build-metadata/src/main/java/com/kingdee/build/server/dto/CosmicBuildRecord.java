package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

/**
*@author 高伟
*@data  2022/4/8 17:35
*@description
**/
@Data
@ApiModel(value = "构建记录详情")
@Document("cosmic_build_record")
public class CosmicBuildRecord {


    @ApiModelProperty(value = "Pipeline传递过来的参数")
    @Field("pipelineParams")
    private PipelineParams pipelineParams;

    @ApiModelProperty(value = "任务传递参数")
    @Field("taskParams")
    private TaskParams taskParams;

    @ApiModelProperty(value = "WEBHOOK传递信息")
    @Field("webhookInfo")
    private WebhookInfo webhookInfo;

    @ApiModelProperty(value = "构建过程信息")
    @Field("buildProcess")
    private BuildProcess buildProcess;

    @Field("buildResult")
    @ApiModelProperty(value = "构建结果信息")
    private BuildResult buildResult;

}
