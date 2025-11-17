package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.dto.custom.CustomPipelineRunDTO;

public interface PipelineRunInterface {

    /**
     * 执行自定义脚本
     * @param customPipelineRunDTO
     * @return
     */
    void execCustomScript(CustomPipelineRunDTO customPipelineRunDTO);
}
