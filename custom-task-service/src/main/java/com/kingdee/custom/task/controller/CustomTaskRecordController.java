package com.kingdee.custom.task.controller;

import com.kingdee.custom.task.dao.CustomTaskRecordDAO;
import com.kingdee.custom.task.dto.BuildArtifactsInfo;
import com.kingdee.custom.task.dto.BuildProcess;
import com.kingdee.custom.task.dto.BuildResultInfo;
import com.kingdee.custom.task.service.CustomTaskRecordService;
import com.kingdee.custom.task.vo.DataResultBuild;
import com.kingdee.custom.task.vo.DataResult;
import com.kingdee.custom.task.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@RestController
@RequestMapping(value = "/custom/record")
@Api(tags = "通用脚本执行任务结果")
public class CustomTaskRecordController {


    @Resource
    private CustomTaskRecordDAO customTaskRecordDAO;

    @Resource
    private CustomTaskRecordService customTaskRecordService;

//
//    @ApiOperation(value = "更新构建准备信息")
//    @PostMapping(value = "/update/prepareInfo/{runId}/{taskId}/{state}")
//    public DataResult updatePrepareInfo(
//            @PathVariable(value = "runId") String runId,
//            @PathVariable(value = "taskId") String taskId,
//            @PathVariable(value = "state") Integer state,
//            @RequestBody BuildPrepare buildPrepare) {
//        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
//        if (record == null) {
//            throw new RuntimeException("没有构建记录信息，无法更新状态！");
//        } else {
//            return DataResultBuild.success(cosmicBuildRecordDAO.updatePrepareInfo(runId, taskId, state, buildPrepare));
//        }
//    }
//
    @ApiOperation(value = "更新构建过程信息")
    @PostMapping(value = "/update/ProcessInfo/{runId}/{taskId}/{state}")
    public DataResult updateBuildProcessInfo(@PathVariable(value = "runId") String runId,
                                             @PathVariable(value = "taskId") String taskId,
                                             @PathVariable(value = "state") Integer state,
                                             @RequestBody BuildProcess buildProcess) throws Exception {
        return customTaskRecordService.updateBuildProcessInfo(runId, taskId, state, buildProcess);
    }


    @ApiOperation(value = "更新任务结果信息")
    @PostMapping(value = "/update/result/{runId}/{taskId}/{state}")
    public DataResult updateBuildResultInfo(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @PathVariable(value = "state") Integer state,
                                            @RequestBody BuildResultInfo buildResultInfo) throws Exception {

        return customTaskRecordService.updateResultInfo(runId, taskId, state, buildResultInfo);
    }

    @ApiOperation(value = "更新构建制品信息")
    @PostMapping(value = "/update/artifacts/{runId}/{taskId}")
    public DataResult updateBuildArtifactsInfo(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @RequestBody BuildResultInfo buildResultInfo) throws Exception {

        return customTaskRecordService.updateBuildArtifactsInfo(runId, taskId, buildResultInfo);
    }

}
