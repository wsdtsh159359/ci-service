package com.kingdee.build.agent.controller;

import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.service.StarsBuildService;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RequestMapping(value = "/stars")
@RestController
@Api(tags = "星辰标准产品构建")
public class StarsBuildController {

    @Resource
    private StarsBuildService starsBuildService;

    @ApiOperation(value = "星辰业务应用构建")
    @PostMapping(value = "/appBuild/{runId}/{taskId}/{template}")
    public DataResult<String> starsAppBuild(@PathVariable(value = "runId") String runId,
                                          @PathVariable(value = "taskId") String taskId,
                                          @PathVariable(value = "template") String template,
                                          @RequestBody StandardParamsDTO standardParamsDTO)throws Exception{
        return starsBuildService.appBuild(runId, taskId, template, standardParamsDTO);
    }


    @ApiOperation(value = "星辰业务应用构建")
    @PostMapping(value = "/frontBuild/{runId}/{taskId}/{template}")
    public DataResult<String> starsFrontBuild(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @PathVariable(value = "template") String template,
                                            @RequestBody StandardParamsDTO standardParamsDTO)throws Exception{
        return starsBuildService.frontBuild(runId, taskId, template, standardParamsDTO);
    }


}
