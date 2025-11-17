package com.kingdee.build.server.controller;

import com.kingdee.build.server.dto.DevopsCallbackDTO;
import com.kingdee.build.server.dto.custom.CustomPipelineRunDTO;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "自定义任务controller")
@RequestMapping(value = "/custom")
@Slf4j
public class CustomTaskController {

    @Resource
    private BuildAgentFeign buildAgentFeign;

    @Resource
    private CommonUtil commonUtil;

    @PostMapping(value = "/execSingleTask")
    @ApiOperation(value = "执行单个自定义任务")
    DataResult execSingleTask(@RequestBody CustomPipelineRunDTO customPipelineRunDTO){
        return buildAgentFeign.execSingleTask(customPipelineRunDTO);
    }


    @PostMapping(value = "/invokePipelineCallback")
    @ApiOperation(value = "回调PIPELINE")
    DataResult invokePipelineCallback(@RequestBody DevopsCallbackDTO devopsCallbackDTO) throws Exception {
        commonUtil.invokePipelineCallback(devopsCallbackDTO);
        return DataResultBuild.success();
    }


}
