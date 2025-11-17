package com.kingdee.sonar.agent.controller;


import com.google.gson.Gson;
import com.kingdee.sonar.agent.dto.StartParamsDTO;
import com.kingdee.sonar.agent.service.CosmicSonarScannerService;
import com.kingdee.sonar.agent.vo.DataResult;
import com.kingdee.sonar.agent.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "Sonar扫描")
@RequestMapping(value = "/sonar/scan")
@Slf4j
public class SonarScannerController {

    @Resource
    private CosmicSonarScannerService sonarScannerService;






    @PostMapping(value = "/start")
    @ApiOperation(value = "启动扫描")
    public DataResult<String> start(@RequestBody StartParamsDTO startParamsDTO){
        log.info("************************");
        log.info("当前请求sonar扫描参数：");
        Gson gson=new Gson();
        log.info(gson.toJson(startParamsDTO));
        return DataResultBuild.success("true".equalsIgnoreCase(startParamsDTO.getIsDiff())?sonarScannerService.execBranchDiffScan(startParamsDTO):sonarScannerService.execFullScan(startParamsDTO));
    }

    @PostMapping(value = "/clean/Cosmic")
    @ApiOperation(value = "执行苍穹星瀚清理")
    public DataResult<String> cleanCosmic(){
        sonarScannerService.cleanCosmicCompleteJob();
        return DataResultBuild.success();
    }



    @PostMapping(value = "/clean/Starry")
    @ApiOperation(value = "执行星空旗舰清理")
    public DataResult<String> cleanStarry(){
        sonarScannerService.cleanStarryCompleteJob();
        return DataResultBuild.success();
    }



}
