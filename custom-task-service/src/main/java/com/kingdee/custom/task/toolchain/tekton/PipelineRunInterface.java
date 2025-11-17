package com.kingdee.custom.task.toolchain.tekton;

import com.kingdee.custom.task.dto.custom.CustomPipelineRunDTO;

public interface PipelineRunInterface {

    /**
     * 执行自定义脚本
     * @param customPipelineRunDTO
     * @return
     */
    void execCustomScript(CustomPipelineRunDTO customPipelineRunDTO);

}
