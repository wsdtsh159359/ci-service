package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.BuildArtifactsInfo;
import com.kingdee.build.server.dto.BuildProcess;
import com.kingdee.build.server.dto.BuildResultInfo;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.RecordSummaryVO;

import java.util.List;


public interface BuildRecordService {


    /**
     * 更新构建结果信息
     *
     * @param runId
     * @param taskId
     * @param state
     * @param buildResultInfo
     * @return
     */
    DataResult updateResultInfo(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo);


    /**
     * 更新构建过程信息
     *
     * @param runId
     * @param taskId
     * @param state
     * @param buildProcess
     * @return
     */
    DataResult updateBuildProcessInfo(String runId, String taskId, Integer state, BuildProcess buildProcess) throws Exception;


    /**
     * 更新构建制品信息
     * @param runId
     * @param taskId
     * @param buildArtifactsInfo
     * @return
     */
    DataResult updateBuildArtifactsInfo(String runId, String taskId, BuildArtifactsInfo buildArtifactsInfo);


    /**
     * 查询耗时最大值
     *
     * @param appName
     * @return
     */
    DataResult<List<RecordSummaryVO>> groupQueryByAppName(String appName);

    /**
     * 平台切jdk17构建 回调pipeline
     * @param runId
     * @param taskId
     * @param state
     * @return
     * @throws Exception
     */
    DataResult updateJdk17CompileResultInfo(String runId, String taskId, Integer state) throws Exception;
}
