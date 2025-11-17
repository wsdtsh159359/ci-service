package com.kingdee.build.server.feign;


import com.kingdee.build.server.dto.BizBosExtParamsDTO;
import com.kingdee.build.server.dto.CancelBuildDto;
import com.kingdee.build.server.dto.MavenMutiProjectParamsDTO;
import com.kingdee.build.server.dto.StandardParamsDTO;
import com.kingdee.build.server.vo.DataResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * @author 高伟
 * @data 2022/4/6 14:25
 * @description 构建服务类Feign
 **/
@FeignClient(name = "build-kubefed-agent", path = "build-kubefed-agent")
public interface BuildKubefedAgentFeign {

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


    @PostMapping(value = "/starrySky/flagShip/staticResourceBuild/{runId}/{taskId}/{template}")
    DataResult<String> staticResourceBuild(@PathVariable(value = "runId") String runId,
                                           @PathVariable(value = "taskId") String taskId,
                                           @PathVariable(value = "template") String template,
                                           @RequestBody StandardParamsDTO standardParamsDTO);


    /**
     * 星空旗舰新增冒烟云容器
     * @param appName
     * @return
     */
    @GetMapping(value = "/starrySky/flagShip/createSmokeCloudContainer")
    DataResult newAppCreateSmokeCloudContainer(@RequestParam(value = "appName")String appName);


    /**
     * 删除全部
     * @return
     */
    @GetMapping(value = "/starrySky/flagShip/deleteAllPipelineRun")
    DataResult deleteAllPipelineRun();



    @PostMapping(value = "/starrySky/flagShip/appBuild/{runId}/{taskId}/{template}")
    DataResult<String> appBuild(
            @PathVariable(value = "runId") String runId,
            @PathVariable(value = "taskId") String taskId,
            @PathVariable(value = "template") String template,
            @RequestBody StandardParamsDTO standardParamsDTO) throws Exception;


    @ApiOperation(value = "业务应用编译期单元测试编译接口")
    @PostMapping(value = "/starrySky/flagShip/appCompile4UnitTest/{runId}/{taskId}/{template}")
    DataResult appCompile4UnitTest(@PathVariable(value = "runId") String runId,
                                   @PathVariable(value = "taskId") String taskId,
                                   @PathVariable(value = "template") String template,
                                   @RequestBody StandardParamsDTO standardParamsDTO);

    /**
     * 删除星空旗舰应用构建流水线
     * @param runName
     * @return
     */
    @GetMapping(value = "/starrySky/flagShip/delete/{runName}")
    DataResult<Boolean> delete(
            @PathVariable(value = "runName") String runName);

    /**
     * 取消业务应用构建
     *
     * @param cancelBuildDto
     * @return
     */
    @PostMapping(value = "/starrySky/flagShip/cancelBizAppBuildProcess")
    DataResult cancelBizAppBuildProcess(
            @RequestBody CancelBuildDto cancelBuildDto);


}
