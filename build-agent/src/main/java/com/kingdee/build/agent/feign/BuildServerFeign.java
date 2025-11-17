package com.kingdee.build.agent.feign;


import com.kingdee.build.agent.dto.BuildPrepare;
import com.kingdee.build.agent.dto.BuildProcess;
import com.kingdee.build.agent.dto.DevopsCallbackDTO;
import com.kingdee.build.agent.vo.DataResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
*@author 高伟
*@data  2022/4/6 14:25
*@description  构建服务类Feign
**/
@FeignClient(name = "build-metadata",path = "build-metadata")
public interface BuildServerFeign {



    @PostMapping(value = "/custom/invokePipelineCallback")
    DataResult invokePipelineCallback(@RequestBody DevopsCallbackDTO devopsCallbackDTO) throws Exception;


    /**
     * 查询构建依赖版本
     * @param domainName
     * @param branchName
     * @return DataResult<String>
     */
    @PostMapping(value = "/cosmicDependency/version/queryByDomainAndBranch/{domainName}/{branchName}")
    DataResult<String> queryByDomainAndBranch(@PathVariable(value = "domainName") String  domainName,
                                       @PathVariable(value = "branchName") String  branchName);

    /**
     * 更新构建准备信息
     * @param buildPrepare
     * @param runId
     * @param taskId
     * @param state
     * @return
     */
    @PostMapping(value = "/cosmic/record/update/prepareInfo/{runId}/{taskId}/{state}")
    DataResult updatePrepareInfo(
            @PathVariable(value = "runId")String runId,
            @PathVariable(value = "taskId")String taskId,
            @PathVariable(value = "state")Integer state,
            @RequestBody BuildPrepare buildPrepare);

    /**
     * 更新构建准备信息
     * @param buildProcess
     * @param runId
     * @param taskId
     * @param state
     * @return
     */
    @PostMapping(value = "/cosmic/record/update/ProcessInfo/{runId}/{taskId}/{state}")
    DataResult updateBuildProcessInfo(
            @PathVariable(value = "runId")String runId,
            @PathVariable(value = "taskId")String taskId,
            @PathVariable(value = "state")Integer state,
            @RequestBody BuildProcess buildProcess);


    @PostMapping(value = "/artifacts/getCosmicVersion")
    DataResult<String> getCosmicVersion()throws Exception;


    @PostMapping(value = "/buildjdk/version/queryByDomain/{domainName}")
    DataResult<String> queryJdkVersionByDomain(@PathVariable(value = "domainName") String  domainName);
}
