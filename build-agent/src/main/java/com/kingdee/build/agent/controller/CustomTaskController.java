package com.kingdee.build.agent.controller;

import com.kingdee.build.agent.dto.custom.CustomPipelineRunDTO;
import com.kingdee.build.agent.service.CosmicBuildService;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "自定义任务")
@RequestMapping(value = "/custom")
@Slf4j public class CustomTaskController {

    @Resource
    private CosmicBuildService cosmicBuildService;


    @PostMapping(value = "/execSingleTask")
    @ApiOperation(value = "执行单个任务")
    DataResult<TaskRun> execSingleTask(@RequestBody CustomPipelineRunDTO customPipelineRunDTO){
        cosmicBuildService.execSingleTask(customPipelineRunDTO);
        return DataResultBuild.success();
    }



//    @PostMapping(value = "/uploadPatchJarToNexus")
//    @ApiOperation(value = "上传补丁包到nexus仓库")
//    DataResult<TaskRun> uploadPatchJarToNexus(@RequestParam(value = "setupVersion")String setupVersion){
//        cosmicBuildService.uploadPatchJarToNexus(setupVersion);
//        return DataResultBuild.success();
//    }

}
