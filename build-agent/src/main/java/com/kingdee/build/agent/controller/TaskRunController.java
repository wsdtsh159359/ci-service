package com.kingdee.build.agent.controller;


import com.kingdee.build.agent.vo.DataResultBuild;
import com.kingdee.build.agent.toolchain.tekton.TaskRunInterface;
import com.kingdee.build.agent.vo.DataResult;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 *@author 高伟
 *@data  2021/3/19 16:46
 *@description 苍穹标准构建
 **/
@RestController
@Api(tags = "构建运行任务")
@RequestMapping(value = "/taskRun")
@Slf4j
public class TaskRunController {

    @Resource
    private TaskRunInterface taskRunInterface;






    @GetMapping(value = "/listByTaskName/{nameSpace}/{taskName}")
    @ApiOperation(value = "通过taskName查询Taskrun集合")
    public DataResult<List<TaskRun>> listByTaskName(
            @PathVariable(value = "nameSpace")String nameSpace,
            @PathVariable(value = "taskName")String taskName){
        return DataResultBuild.success(taskRunInterface.listByTaskName(nameSpace,taskName));
    }


    @GetMapping(value = "/getByNameInNs/{nameSpace}/{taskRunName}")
    @ApiOperation(value = "通过taskName查询Taskrun集合")
    public DataResult<TaskRun> getByNameInNs(
            @PathVariable(value = "nameSpace")String nameSpace,
            @PathVariable(value = "taskRunName")String taskRunName){
        return DataResultBuild.success(taskRunInterface.getByName(nameSpace,taskRunName));
    }


    @GetMapping(value = "/cleanHistoryBuildArtifacts")
    @ApiOperation(value = "删除历史构建制品")
    public DataResult cleanHistoryBuildArtifacts(
            @RequestParam(value = "serverId")String serverId,
            @RequestParam(value = "repositoryPath")String repositoryPath){
        taskRunInterface.cleanHistoryBuildArtifacts(serverId,repositoryPath);
        return DataResultBuild.success();
    }




}
