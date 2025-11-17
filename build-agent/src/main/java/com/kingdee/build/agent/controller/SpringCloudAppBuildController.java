package com.kingdee.build.agent.controller;


import com.kingdee.build.agent.dto.MavenMutiProjectParamsDTO;
import com.kingdee.build.agent.service.SpringCloudBuildService;
import com.kingdee.build.agent.toolchain.tekton.TaskRunInterface;
import com.kingdee.build.agent.vo.DataResult;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 *@author 高伟
 *@data  2021/3/19 16:46
 *@description SpringCloud应用构建
 **/
@RestController
@Api(tags = "SpringCloud应用构建")
@RequestMapping(value = "/springcloud")
@Slf4j
public class SpringCloudAppBuildController {



    @Resource
    private SpringCloudBuildService springCloudBuildService;


    @Resource
    private TaskRunInterface taskRunInterface;



    @ApiOperation(value = "运行maven多模块Pipeline任务")
    @PostMapping(value = "/mavenMuti")
    public DataResult<PipelineRun> mavenMuti(@RequestBody MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO)throws Exception{
        return springCloudBuildService.runMavenMutiJobPipeline(mavenMutiProjectParamsDTO);
    }





    @ApiOperation(value = "删除命名空间内全部的taskrun")
    @GetMapping(value = "/deleteAllTaskRunInNs")
    public void deleteAllTaskRunInNs(@RequestParam(value = "namespace",defaultValue = "default") String namespace){
        taskRunInterface.deleteAllInNs(namespace);
    }




}
