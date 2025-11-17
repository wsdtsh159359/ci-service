package com.kingdee.build.agent.controller;


import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.service.StarrySkyFlagShipBuildService;
import com.kingdee.build.agent.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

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





    @GetMapping(value = "/createSmokeCloudContainer")
    @ApiOperation(value = "新增应用创建冒烟云容器")
    public DataResult newAppCreateSmokeCloudContainer(@RequestParam(value = "cloudName") String cloudName,@RequestParam(value = "appName")String appName){
        return starrySkyFlagShipBuildService.newAppCreateSmokeCloudContainer(cloudName,appName);
    }
}
