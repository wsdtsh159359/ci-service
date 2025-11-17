package com.kingdee.custom.task.service;

//import com.kingdee.custom.task.dto.BuildArtifactsInfo;
import com.kingdee.custom.task.dto.BuildArtifactsInfo;
import com.kingdee.custom.task.dto.BuildProcess;
import com.kingdee.custom.task.dto.BuildResultInfo;
import com.kingdee.custom.task.vo.DataResult;
//import com.kingdee.custom.task.vo.RecordSummaryVO;

import java.util.List;


public interface CustomTaskRecordService {


    /**
     * 更新构建结果信息
     *
     * @param runId
     * @param taskId
     * @param state
     * @param buildResultInfo
     * @return
     */
    DataResult updateBuildResultInfo(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo);

    DataResult updateTaskResultInfo(String runId, String taskId, Integer state);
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
     * @param buildResultInfo
     * @return
     */
   DataResult updateBuildArtifactsInfo(String runId, String taskId, BuildResultInfo buildResultInfo);


    DataResult updateResultInfo(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo);

}
