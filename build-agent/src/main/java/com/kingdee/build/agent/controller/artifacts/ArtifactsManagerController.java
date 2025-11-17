package com.kingdee.build.agent.controller.artifacts;

import com.kingdee.build.agent.service.ArtifactsManagerService;
import com.kingdee.build.agent.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping(value = "/artifacts")
@Api(tags = "制品管理")
public class ArtifactsManagerController {

    @Resource
    private ArtifactsManagerService artifactsManagerService;



    @ApiOperation(value = "更新本地开发环境制品")
    @GetMapping(value = "/updateLocalDev")
    public DataResult updateLocalDev(@RequestParam(value = "runId")String runId,
            @RequestParam(value = "taskId")String taskId,
            @RequestParam(value = "domainName")String domainName,
                                     @RequestParam(value = "featureName")String featureName) throws Exception {
        return artifactsManagerService.updateLocalDev(runId,taskId,domainName, featureName);
    }
}