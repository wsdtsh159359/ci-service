package com.kingdee.build.agent.service;

import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.vo.DataResult;

import java.io.IOException;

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
     * 新增应用创建冒烟容器
     * @param appName
     * @return
     */
    DataResult newAppCreateSmokeCloudContainer(String cloudName,String appName);
}
