package com.kingdee.build.agent.service;

import com.kingdee.build.agent.dto.BizBosExtParamsDTO;
import com.kingdee.build.agent.dto.CancelBuildDto;
import com.kingdee.build.agent.dto.DeleteTektonJobVo;
import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.dto.custom.CustomPipelineRunDTO;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;

/**
 * 苍穹构建服务
 */
public interface CosmicBuildService {



    DataResult<String> bosAppBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException;


    DataResult<String> startBosClientBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO);


    DataResult<String> staticResourceBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO);

    /**
     * 星瀚标准业务应用构建
     *
     * @param runId
     * @param templateName      模版名称
     * @param standardParamsDTO
     * @return
     * @throws IOException
     * @Param taskId
     */
    DataResult<String> standardBizAppBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException;


    /**
     * DMP项目Rm自定义控件构建
     *
     * @param runId
     * @param templateName      模版名称
     * @param standardParamsDTO
     * @return
     * @throws IOException
     * @Param taskId
     */
    DataResult<String> rmCustomControlBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException;

    /**
     * 星瀚biz-bos-ext应用构建
     *
     * @param runId
     * @param taskId
     * @param bizBosExtParamsDTO
     * @return
     */
    DataResult<String> standardBizBosExtAppBuild(String runId, String taskId, BizBosExtParamsDTO bizBosExtParamsDTO);

    /**
     * 取消星瀚标准业务应用构建进程
     *
     * @param cancelBuildDto
     * @return
     */
    DataResult cancelBizAppBuildProcess(CancelBuildDto cancelBuildDto)throws Exception;


    /**
     * 查询
     */
    PipelineRun queryByName(String runNam);

    /**
     * 删除任务
     * @param deleteTektonJobVo
     */
    void deleteTektonJob(DeleteTektonJobVo deleteTektonJobVo);


    /**
     * 清理已经完成的任务
     */
    void cleanCompletePipelineBuildJob();


    void cleanCompleteCustomTaskJob();

    DataResult uploadHistoryDependency(String patchVersion);

    void   execSingleTask(CustomPipelineRunDTO customPipelineRunDTO);
}
