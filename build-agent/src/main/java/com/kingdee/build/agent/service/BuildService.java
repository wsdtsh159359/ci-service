package com.kingdee.build.agent.service;

import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.vo.DataResult;

import java.io.IOException;

public interface BuildService {

    /**
     * 精斗云业务应用构建
     * @param runId
     * @param taskId
     * @param templateName
     * @param standardParamsDTO
     * @return
     * @throws IOException
     */
    DataResult<String> appBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException;

    /**
     * 精斗云前端构建
     * @param runId
     * @param taskId
     * @param template
     * @param standardParamsDTO
     * @return
     */
    DataResult<String> frontBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO) throws IOException;

}
