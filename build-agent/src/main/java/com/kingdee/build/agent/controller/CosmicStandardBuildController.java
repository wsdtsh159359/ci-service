package com.kingdee.build.agent.controller;


import com.kingdee.build.agent.dto.BizBosExtParamsDTO;
import com.kingdee.build.agent.dto.CancelBuildDto;
import com.kingdee.build.agent.dto.DeleteTektonJobVo;
import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.service.CosmicBuildService;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


/**
 * @author 高伟
 * @data 2021/3/19 16:46
 * @description 苍穹标准构建
 **/
@RestController
@Api(tags = "苍穹标准产品构建")
@RequestMapping(value = "/cosmic/standard")
@Slf4j
@EnableAsync
public class CosmicStandardBuildController {

    @Resource
    private CosmicBuildService cosmicBuildService;

    @ApiOperation(value = "平台应用构建")
    @PostMapping(value = "/bosAppBuild/{runId}/{taskId}/{template}")
    public DataResult<String> bosAppBuild(@PathVariable(value = "runId") String runId,
                                             @PathVariable(value = "taskId") String taskId,
                                             @PathVariable(value = "template") String template,
                                             @RequestBody StandardParamsDTO standardParamsDTO)throws Exception{
        return cosmicBuildService.bosAppBuild(runId, taskId, template, standardParamsDTO);
    }


    @ApiOperation(value = "平台前端应用构建")
    @PostMapping(value = "/bosClientBuild/{runId}/{taskId}/{template}")
    public DataResult<String> bosClientBuild(@PathVariable(value = "runId") String runId,
                                             @PathVariable(value = "taskId") String taskId,
                                             @PathVariable(value = "template") String template,
                                             @RequestBody StandardParamsDTO standardParamsDTO){
        return cosmicBuildService.startBosClientBuild(runId, taskId, template, standardParamsDTO);
    }


    @ApiOperation(value = "静态资源构建")
    @PostMapping(value = "/staticResourceBuild/{runId}/{taskId}/{template}")
    public DataResult<String> staticResourceBuild(@PathVariable(value = "runId") String runId,
                                          @PathVariable(value = "taskId") String taskId,
                                          @PathVariable(value = "template") String template,
                                          @RequestBody StandardParamsDTO standardParamsDTO)throws Exception{
        return cosmicBuildService.staticResourceBuild(runId, taskId, template, standardParamsDTO);
    }



    @ApiOperation(value = "业务应用构建")
    @PostMapping(value = "/bizAppBuild/{runId}/{taskId}/{template}")
    public DataResult<String> standardBizAppBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @PathVariable(value = "template") String template,
            @RequestBody StandardParamsDTO standardParamsDTO) throws Exception {
        return cosmicBuildService.standardBizAppBuild(runId, taskId, template, standardParamsDTO);
    }



    @ApiOperation(value = "DMP项目rm自定义控件构建")
    @PostMapping(value = "/rmCustomControlBuild/{runId}/{taskId}/{template}")
    public DataResult<String> rmCustomControlBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @PathVariable(value = "template") String template,
            @RequestBody StandardParamsDTO standardParamsDTO) throws Exception {
         return cosmicBuildService.rmCustomControlBuild(runId, taskId, template, standardParamsDTO);
    }

    @ApiOperation(value = "业务biz-bos-ext应用构建")
    @PostMapping(value = "/bizBosExtAppBuild/{runId}/{taskId}")
    public DataResult<String> standardBizBosExtAppBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @RequestBody BizBosExtParamsDTO bizBosExtParamsDTO) throws Exception {

        return cosmicBuildService.standardBizBosExtAppBuild(runId, taskId, bizBosExtParamsDTO);
    }


    @ApiOperation(value = "取消星瀚业务应用构建进程")
    @PostMapping(value = "/cancelBizAppBuildProcess")
    public DataResult cancelBizAppBuildProcess(
                                               @RequestBody CancelBuildDto cancelBuildDto)throws Exception {

        return cosmicBuildService.cancelBizAppBuildProcess(cancelBuildDto);
    }

    @ApiOperation(value = "通过名称查询")
    @GetMapping(value = "/queryByName/{runName}/")
    public PipelineRun queryByName(@PathVariable(value = "runName")String runName){
        return cosmicBuildService.queryByName(runName);
    }




    @ApiOperation(value = "删除Tekton任务")
    @PostMapping(value = "/deleteTektonPipelineRun")
    public DataResult deleteTektonJob(
            @RequestBody DeleteTektonJobVo deleteTektonJobVo)throws Exception {
        cosmicBuildService.deleteTektonJob(deleteTektonJobVo);
        return DataResultBuild.success();
    }

    @ApiOperation(value = "上传历史开发依赖")
    @GetMapping(value = "/uploadHistoryDependcy/{patchVersion}/")
    public DataResult uploadHistoryDependency(@PathVariable(value = "patchVersion")String patchVersion){
        return cosmicBuildService.uploadHistoryDependency(patchVersion);
    }
}
