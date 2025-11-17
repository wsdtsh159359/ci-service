package com.kingdee.build.kubefed.agent.service;

import com.kingdee.build.kubefed.agent.dto.CancelBuildDto;
import com.kingdee.build.kubefed.agent.dto.StandardParamsDTO;
import com.kingdee.build.kubefed.agent.vo.DataResult;

import java.io.IOException;
import java.util.List;

public interface StarrySkyFlagShipBuildService {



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
     * 静态资源构建
     *
     * @param runId
     * @param templateName      模版名称
     * @param standardParamsDTO
     * @return
     * @throws IOException
     * @Param taskId
     */
    DataResult<String> staticResourceBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException;
    /**
     * 星瀚标准业务应用编译(提供给编译期单元测试服务使用)
     * @param runId
     * @param taskId
     * @param standardParamsDTO
     * @return
     * @throws IOException
     * @Param taskId
     */
    DataResult<String> standardBizAppCompile(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException;

    /**
     * 新增应用创建冒烟容器
     * @param appName
     * @return
     */
    DataResult newAppCreateSmokeCloudContainer(String cloudName,String appName);


    /**
     * 删除
     * @param runName
     * @return
     */
    DataResult<Boolean> delete(String runName);


    /**
     * 删除全部流水线
     * @return
     *
     */
    void deleteAll();

    /**
     * 取消任务
     * @param cancelBuildDto
     * @return
     */
    DataResult cancelBizAppBuildProcess(CancelBuildDto cancelBuildDto)throws Exception;


    /**
     * 查看运行成功的PIPELINERUN
     * @return
     */
    void cleanCompletedPipelineRun();

}
