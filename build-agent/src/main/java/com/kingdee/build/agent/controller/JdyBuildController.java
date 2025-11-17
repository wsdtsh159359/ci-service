package com.kingdee.build.agent.controller;

import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.service.BuildService;
import com.kingdee.build.agent.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RequestMapping(value = "/jdy")
@RestController
@Api(tags = "精斗云标准产品构建")
public class JdyBuildController {

    @Resource
    private BuildService jdyBuildService;

    @ApiOperation(value = "精斗云业务应用构建")
    @PostMapping(value = "/appBuild/{runId}/{taskId}/{template}")
    public DataResult<String> starsAppBuild(@PathVariable(value = "runId") String runId,
                                          @PathVariable(value = "taskId") String taskId,
                                          @PathVariable(value = "template") String template,
                                          @RequestBody StandardParamsDTO standardParamsDTO)throws Exception{
        return jdyBuildService.appBuild(runId, taskId, template, standardParamsDTO);
    }


    @ApiOperation(value = "精斗云前端构建")
    @PostMapping(value = "/frontBuild/{runId}/{taskId}/{template}")
    public DataResult<String> jdyFrontBuild(@PathVariable(value = "runId") String runId,
                                            @PathVariable(value = "taskId") String taskId,
                                            @PathVariable(value = "template") String template,
                                            @RequestBody StandardParamsDTO standardParamsDTO)throws Exception{
        return jdyBuildService.frontBuild(runId, taskId, template, standardParamsDTO);
    }

}
