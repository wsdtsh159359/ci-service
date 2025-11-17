package com.kingdee.build.server.feign;


import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.dto.custom.CustomPipelineRunDTO;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @author 高伟
 * @data 2022/4/6 14:25
 * @description 构建服务类Feign
 **/
@FeignClient(name = "build-agent", path = "build-agent")
public interface BuildAgentFeign {


    @GetMapping(value = "/artifacts/updateLocalDev/")
    public DataResult updateLocalDev(
            @RequestParam(value = "runId")String runId,
            @RequestParam(value = "taskId")String taskId,
            @RequestParam(value = "domainName")String domainName,
            @RequestParam(value = "featureName")String featureName);


    @PostMapping(value = "/custom/execSingleTask")
    @ApiOperation(value = "执行单个自定义任务")
    DataResult execSingleTask(@RequestBody CustomPipelineRunDTO customPipelineRunDTO);



    /**
     * 启动业务应用构建
     *
     * @param standardParamsDTO
     * @return DataResult
     */
    @PostMapping(value = "/cosmic/standard/bizAppBuild/{runId}/{taskId}/{template}")
    DataResult startBizAppBuild(@PathVariable(value = "runId") String runId,
                                @PathVariable(value = "taskId") String taskId,
                                @PathVariable(value = "template") String template,
                                @RequestBody StandardParamsDTO standardParamsDTO);

    /**
     * 启动DMP项目rm自定义控件构建
     *
     * @param standardParamsDTO
     * @return DataResult
     */
    @PostMapping(value = "/cosmic/standard/rmCustomControlBuild/{runId}/{taskId}/{template}")
    DataResult rmCustomControlBuild(@PathVariable(value = "runId") String runId,
                                @PathVariable(value = "taskId") String taskId,
                                @PathVariable(value = "template") String template,
                                @RequestBody StandardParamsDTO standardParamsDTO);

    /**
     * 启动静态资源构建
     * @param runId
     * @param taskId
     * @param template
     * @param standardParamsDTO
     * @return
     */
    @PostMapping(value = "/cosmic/standard/staticResourceBuild/{runId}/{taskId}/{template}")
    DataResult<String> staticResourceBuild(@PathVariable(value = "runId") String runId,
                                             @PathVariable(value = "taskId") String taskId,
                                             @PathVariable(value = "template") String template,
                                             @RequestBody StandardParamsDTO standardParamsDTO);



    @PostMapping(value = "/cosmic/standard/bosAppBuild/{runId}/{taskId}/{template}")
    DataResult<String> bosAppBuild(@PathVariable(value = "runId") String runId,
                                   @PathVariable(value = "taskId") String taskId,
                                   @PathVariable(value = "template") String template,
                                   @RequestBody StandardParamsDTO standardParamsDTO);


    /**
     * 平台前端应用构建
     * @param runId
     * @param taskId
     * @param template
     * @param standardParamsDTO
     * @return
     */
    @PostMapping(value = "/cosmic/standard/bosClientBuild/{runId}/{taskId}/{template}")
    DataResult<String> bosClientBuild(@PathVariable(value = "runId") String runId,
                                   @PathVariable(value = "taskId") String taskId,
                                   @PathVariable(value = "template") String template,
                                   @RequestBody StandardParamsDTO standardParamsDTO);


    @GetMapping(value = "/starrySky/flagShip/createSmokeCloudContainer")
    DataResult newAppCreateSmokeCloudContainer(@RequestParam(value = "cloudName") String cloudName,@RequestParam(value = "appName")String appName);

    /**
     * 启动biz-bos-ext应用构建
     *
     * @param runId
     * @param taskId
     * @param bizBosExtParamsDTO
     * @return
     */
    @PostMapping(value = "/cosmic/standard/bizBosExtAppBuild/{runId}/{taskId}")
    DataResult standardBizBosExtAppBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @RequestBody BizBosExtParamsDTO bizBosExtParamsDTO);


    /**
     * 取消业务应用构建
     *
     * @param cancelBuildDto
     * @return
     */
    @PostMapping(value = "/cosmic/standard/cancelBizAppBuildProcess")
     DataResult cancelBizAppBuildProcess(
            @RequestBody CancelBuildDto cancelBuildDto);

    /**
     * Soringcloud应用maven工程
     *
     * @param mavenMutiProjectParamsDTO
     * @return
     */
    @PostMapping(value = "/springcloud/mavenMuti")
    DataResult mavenMuti(@RequestBody MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO) throws Exception;


    @PostMapping(value = "/log/sendErrLog")
    void sendErrLog(@RequestParam(value = "runId") String runId,
                              @RequestParam(value = "taskId",defaultValue = "taskId") String taskId,
                              @RequestBody String log);


    @PostMapping(value = "/log/sendInfoLog")
    void sendInfoLog(@RequestParam(value = "runId") String runId,
                    @RequestParam(value = "taskId",defaultValue = "taskId") String taskId,
                    @RequestBody String log);


    @ApiOperation(value = "业务应用构建")
    @PostMapping(value = "/starrySky/flagShip/appBuild/{runId}/{taskId}/{template}")
    DataResult<String> appBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @PathVariable(value = "template") String template,
            @RequestBody StandardParamsDTO standardParamsDTO) throws Exception;

    @ApiOperation(value = "删除Tekton运行流水线")
    @PostMapping(value = "/cosmic/standard/deleteTektonPipelineRun")
    DataResult deleteTektonJob(
            @RequestBody DeleteTektonJobVo deleteTektonJobVo);


    @ApiOperation(value = "上传历史开发依赖")
    @GetMapping(value = "/cosmic/standard/uploadHistoryDependcy/{patchVersion}/")
    DataResult uploadHistoryDependency(@PathVariable(value = "patchVersion")String patchVersion);

    @GetMapping(value = "/log/testLogService")
    public void testLogService()throws Exception;



    @PostMapping(value = "/stars/appBuild/{runId}/{taskId}/{template}")
    DataResult<String> starsAppBuild(@PathVariable(value = "runId") String runId,
                                          @PathVariable(value = "taskId") String taskId,
                                          @PathVariable(value = "template") String template,
                                          @RequestBody StandardParamsDTO standardParamsDTO)throws Exception;

    @PostMapping(value = "/stars/frontBuild/{runId}/{taskId}/{template}")
    DataResult<String> starsFrontBuild(@PathVariable(value = "runId") String runId,
                                     @PathVariable(value = "taskId") String taskId,
                                     @PathVariable(value = "template") String template,
                                     @RequestBody StandardParamsDTO standardParamsDTO)throws Exception;

    @PostMapping(value = "/image/emePatch/rebuild/{patchVersion}")
    DataResult<String> emePatchReBuild(@PathVariable(value = "patchVersion")String patchVersion);

    @PostMapping(value = "/jdy/appBuild/{runId}/{taskId}/{template}")
    DataResult<String> jdyAppBuild(@PathVariable(value = "runId") String runId,
                                     @PathVariable(value = "taskId") String taskId,
                                     @PathVariable(value = "template") String template,
                                     @RequestBody StandardParamsDTO standardParamsDTO)throws Exception;

    @PostMapping(value = "/jdy/frontBuild/{runId}/{taskId}/{template}")
    DataResult<String> jdyFrontBuild(@PathVariable(value = "runId") String runId,
                                       @PathVariable(value = "taskId") String taskId,
                                       @PathVariable(value = "template") String template,
                                       @RequestBody StandardParamsDTO standardParamsDTO)throws Exception;

}
