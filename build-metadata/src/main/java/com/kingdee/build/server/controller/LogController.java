package com.kingdee.build.server.controller;


import com.kingdee.build.server.feign.BuildAgentFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "构建日志")
@RequestMapping(value = "/log")
@Slf4j
public class LogController {


    @Resource
    private BuildAgentFeign buildAgentFeign;

    @ApiOperation(value = "测试日志服务")
    @GetMapping(value = "/testLogService")
    public void testLogService()throws Exception{
        buildAgentFeign.testLogService();
    }

}
