package com.kingdee.build.server.controller.build;


import com.kingdee.build.server.dao.CosmicBuildRecordDAO;
import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.service.BuildRecordService;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import com.kingdee.build.server.vo.RecordSummaryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping(value = "/cosmic/record")
@Api(tags = "苍穹/星瀚构建记录")
public class CosmicBuildRecordController {


    @Resource
    private CosmicBuildRecordDAO cosmicBuildRecordDAO;

    @Resource
    private BuildRecordService buildRecordService;

    @ApiOperation(value = "存储基础信息")
    @PostMapping(value = "/save/iniInfo")
    public DataResult saveInitInfo(@RequestBody CosmicBuildRecord cosmicBuildRecord) {
        CosmicBuildRecord record = cosmicBuildRecordDAO.save(cosmicBuildRecord);
        return DataResultBuild.success(record);
    }


    @ApiOperation(value = "更新构建准备信息")
    @PostMapping(value = "/update/prepareInfo/{runId}/{taskId}/{state}")
    public DataResult updatePrepareInfo(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @PathVariable(value = "state") Integer state,
            @RequestBody BuildPrepare buildPrepare) {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("没有构建记录信息，无法更新状态！");
        } else {
            return DataResultBuild.success(cosmicBuildRecordDAO.updatePrepareInfo(runId, taskId, state, buildPrepare));
        }
    }

    @ApiOperation(value = "更新构建过程信息")
    @PostMapping(value = "/update/ProcessInfo/{runId}/{taskId}/{state}")
    public DataResult updateBuildProcessInfo(@PathVariable(value = "runId") String runId,
                                             @PathVariable(value = "taskId") String taskId,
                                             @PathVariable(value = "state") Integer state,
                                             @RequestBody BuildProcess buildProcess) throws Exception {
        return buildRecordService.updateBuildProcessInfo(runId, taskId, state, buildProcess);
    }


    @ApiOperation(value = "更新构建结果信息")
    @PostMapping(value = "/update/result/{runId}/{taskId}/{state}")
    public DataResult updateBuildResultInfo(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @PathVariable(value = "state") Integer state,
                                            @RequestBody BuildResultInfo buildResultInfo) throws Exception {

        return buildRecordService.updateResultInfo(runId, taskId, state, buildResultInfo);
    }


    @ApiOperation(value = "更新构建制品信息")
    @PostMapping(value = "/update/artifacts/{runId}/{taskId}")
    public DataResult updateBuildArtifactsInfo(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @RequestBody BuildArtifactsInfo buildArtifactsInfo) throws Exception {

        return buildRecordService.updateBuildArtifactsInfo(runId, taskId, buildArtifactsInfo);
    }



    @ApiOperation(value = "分组查询")
    @GetMapping(value = "groupQuery/{appName}")
    public DataResult<List<RecordSummaryVO>> groupQueryByAppName(@PathVariable(value = "appName") String appName) {
        return buildRecordService.groupQueryByAppName(appName);
    }


    @ApiOperation(value = "jdk17构建服务回调pipeline更新结果信息")
    @PostMapping(value = "/update/Jdk17Compile/result/{runId}/{taskId}/{state}")
    public DataResult updateJdk17CompileResultInfo(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @PathVariable(value = "state") Integer state) throws Exception {

        return buildRecordService.updateJdk17CompileResultInfo(runId, taskId, state);
    }

}
