package com.kingdee.custom.task.controller;

import com.kingdee.custom.task.dto.CancelBuildDto;
import com.kingdee.custom.task.dto.custom.CustomPipelineRunDTO;
import com.kingdee.custom.task.service.CustomScriptService;
import com.kingdee.custom.task.service.impl.CleanTaskJobService;
import com.kingdee.custom.task.vo.DataResult;
import com.kingdee.custom.task.vo.DataResultBuild;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;

@RestController
@Api(tags = "自定义任务")
@RequestMapping(value = "/custom/standard")
@Slf4j public class CustomTaskController {

    @Resource
    private CustomScriptService cosmicBuildService;

    @Resource

    private CleanTaskJobService cleanTaskJobService;

    @PostMapping(value = "/execCustomTask")
    @ApiOperation(value = "执行任务")
    DataResult<String> execCustomTaskIntranet(@RequestBody CustomPipelineRunDTO customPipelineRunDTO){
        log.info("当前自定义任务请求runId:"+customPipelineRunDTO.getRunId());
        log.info("当前自定义任务请求taskId:"+customPipelineRunDTO.getTaskId());
        return cosmicBuildService.execCustomPipelineTask(customPipelineRunDTO);
    }
    /**
     *
     * @param
     * @return
     */
    @PostMapping(value = "/registerCustomTask")
    @ApiOperation(value = "注册自定义脚本服务")
    DataResult<String> registerTask(@RequestBody CustomPipelineRunDTO customPipelineRunDTO){
        return cosmicBuildService.registerTask(customPipelineRunDTO);
    }

    @ApiOperation(value = "取消通用任务进程")
    @PostMapping(value = "/cancelCustomTaskProcess")
    public DataResult cancelCustomTaskProcess(@RequestBody CancelBuildDto cancelBuildDto) throws Exception {
        return cosmicBuildService.cancelCustomTaskProcess(cancelBuildDto);
    }

    @ApiOperation(value = "查询通用任务job")
    @PostMapping(value = "/queryCustomTaskJobDetails")
    public DataResult queryCustomTaskJobDetails(@RequestBody CancelBuildDto cancelBuildDto) throws Exception {
        return cosmicBuildService.queryCustomJobDetails(cancelBuildDto);
    }

    @ApiOperation(value = "删除已完成的taskJob")
    @PostMapping(value = "/cleanTaskJob")
    public DataResult cleanTaskJob()  {
        cleanTaskJobService.cleanCompleteTaskJob();
        return DataResultBuild.success();
    }


    @PostMapping("/registerCustomTask1")
    public DataResult registerTask(HttpServletRequest request) {
        try {
            // 读取原始请求体
            String rawRequest = readRawRequestBody(request);
            // 打印完整请求报文（包含所有内容，包括特殊字符和换行）
            log.info("接收到原始请求报文：\n{}", rawRequest);
            // 这里可以添加后续业务逻辑（如手动解析rawRequest）
            return  DataResultBuild.success("原始请求已接收并打印");
        } catch (IOException e) {
            log.error("读取请求体失败", e);
            return DataResultBuild.fail("读取请求体失败");
        }
    }

    // 工具方法：从HttpServletRequest中读取原始请求体
    private String readRawRequestBody(HttpServletRequest request) throws IOException {
        // 使用BufferedReader逐行读取请求体
        StringBuilder requestBody = new StringBuilder();
        String line;
        BufferedReader reader = request.getReader();
        while ((line = reader.readLine()) != null) {
            requestBody.append(line);
        }
        return requestBody.toString();
    }

}
