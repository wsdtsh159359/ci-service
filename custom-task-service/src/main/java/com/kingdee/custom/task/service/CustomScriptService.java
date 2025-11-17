package com.kingdee.custom.task.service;

import com.kingdee.custom.task.dto.CancelBuildDto;
import com.kingdee.custom.task.dto.PipelineDetailsDTO;
import com.kingdee.custom.task.dto.custom.CustomPipelineRunDTO;
import com.kingdee.custom.task.vo.DataResult;
import io.fabric8.tekton.client.TektonClient;

/**
 * 苍穹构建服务
 */
public interface CustomScriptService {

    void cleanCompleteCustomTaskJob();

    DataResult<String> execCustomPipelineTask(CustomPipelineRunDTO customPipelineRunDTO);

    DataResult<String> registerTask(CustomPipelineRunDTO customPipelineRunDTO);

    DataResult<String> cancelCustomTaskProcess(CancelBuildDto cancelBuildDto) throws Exception;


    DataResult<PipelineDetailsDTO> queryCustomJobDetails(CancelBuildDto cancelBuildDto) throws Exception;


    DataResult<String> deletePipelineRun(CancelBuildDto cancelBuildDto);


}
