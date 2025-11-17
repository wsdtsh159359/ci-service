package com.kingdee.custom.task.controller;


import com.kingdee.custom.task.service.LogService;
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
    private LogService logService;

//    @ApiOperation(value = "获取已完成的容器日志")
//    @GetMapping(value = "/getCompleteContainer")
//   public String getTektonBuildLog(@RequestParam(value = "podName") String podName,
//                                   @RequestParam(value = "containerName",defaultValue = "app-build") String containerName,
//                                   @RequestParam(value = "namespace",defaultValue = "tekton-pipelines") String namespace)throws Exception{
//       return logService.queryBuildLog(namespace,podName,containerName);
//   }


    @ApiOperation(value = "发送错误日志消息到websocket")
    @PostMapping(value = "/sendErrLog")
    public void sendErrLog(@RequestParam(value = "runId") String runId,
                                    @RequestParam(value = "taskId",defaultValue = "taskId") String taskId,
                                    @RequestBody String log)throws Exception{
         logService.sendErrLog(runId, taskId, log);
    }

    @ApiOperation(value = "发送正常日志消息到websocket")
    @PostMapping(value = "/sendInfoLog")
    public void sendInfoLog(@RequestParam(value = "runId") String runId,
                           @RequestParam(value = "taskId",defaultValue = "taskId") String taskId,
                           @RequestBody String log)throws Exception{
        logService.sendInfoLog(runId, taskId, log);
    }







    @ApiOperation(value = "测试日志服务")
    @GetMapping(value = "/testLogService")
    public void testLogService()throws Exception{
        logService.testLogService();
    }

}
