package com.kingdee.build.kubefed.agent.controller;


import com.kingdee.build.kubefed.agent.dto.CancelBuildDto;
import com.kingdee.build.kubefed.agent.dto.StandardParamsDTO;
import com.kingdee.build.kubefed.agent.service.StarrySkyFlagShipBuildService;
import com.kingdee.build.kubefed.agent.vo.DataResult;
import com.kingdee.build.kubefed.agent.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

@RestController
@Api(tags = "星空旗舰应用产品构建")
@RequestMapping(value = "/starrySky/flagShip")
@Slf4j
public class StarrySkyFlagShipBuildController {


    @Resource
    private StarrySkyFlagShipBuildService starrySkyFlagShipBuildService;


    @ApiOperation(value = "业务应用构建")
    @PostMapping(value = "/appBuild/{runId}/{taskId}/{template}")
    public DataResult<String> appBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @PathVariable(value = "template") String template,
            @RequestBody StandardParamsDTO standardParamsDTO) throws Exception {
        return starrySkyFlagShipBuildService.standardBizAppBuild(runId, taskId, template, standardParamsDTO);
    }


    @PostMapping(value = "/staticResourceBuild/{runId}/{taskId}/{template}")
    DataResult<String> staticResourceBuild(@PathVariable(value = "runId") String runId,
                                           @PathVariable(value = "taskId") String taskId,
                                           @PathVariable(value = "template") String template,
                                           @RequestBody StandardParamsDTO standardParamsDTO) throws IOException {
        return starrySkyFlagShipBuildService.staticResourceBuild(runId, taskId, template, standardParamsDTO);
    }

    @ApiOperation(value = "业务应用编译期单元测试编译接口")
    @PostMapping(value = "/appCompile4UnitTest/{runId}/{taskId}/{template}")
    public DataResult appCompile4UnitTest(@PathVariable(value = "runId") String runId,
                                         @PathVariable(value = "taskId") String taskId,
                                         @PathVariable(value = "template") String template,
                                         @RequestBody StandardParamsDTO standardParamsDTO)throws Exception {
        return starrySkyFlagShipBuildService.standardBizAppCompile(runId, taskId, template, standardParamsDTO);
    }


    @GetMapping(value = "/createSmokeCloudContainer")
    @ApiOperation(value = "新增应用创建冒烟云容器")
    public DataResult newAppCreateSmokeCloudContainer(@RequestParam(value = "cloudName")String cloudName,@RequestParam(value = "appName")String appName){
        return starrySkyFlagShipBuildService.newAppCreateSmokeCloudContainer(cloudName,appName);
    }

    @ApiOperation(value = "按名称删除构建流水线")
    @GetMapping(value = "/delete/{runName}")
    public DataResult<Boolean> delete(
            @PathVariable(value = "runName") String runName)
            {
        return starrySkyFlagShipBuildService.delete(runName);
    }


    @ApiOperation(value = "删除全部构建流水线")
    @GetMapping(value = "/deleteAllPipelineRun")
    public DataResult deleteAllPipelineRun()
    {
        starrySkyFlagShipBuildService.deleteAll();
        return DataResultBuild.success();
    }




    @ApiOperation(value = "取消应用构建进程")
    @PostMapping(value = "/cancelBizAppBuildProcess")
    public DataResult cancelBizAppBuildProcess(
            @RequestBody CancelBuildDto cancelBuildDto)throws Exception {

        return starrySkyFlagShipBuildService.cancelBizAppBuildProcess(cancelBuildDto);
    }




}
