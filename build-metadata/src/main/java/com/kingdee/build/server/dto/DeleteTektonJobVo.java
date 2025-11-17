package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "删除TEKTON任务VO")
public class DeleteTektonJobVo {

    private String workspaceName;

    private String pipelineRunName;
}
