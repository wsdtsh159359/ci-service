package com.kingdee.build.kubefed.agent.feign;


import com.kingdee.build.kubefed.agent.dto.BuildPrepare;
import com.kingdee.build.kubefed.agent.vo.DataResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "build-metadata",path = "build-metadata")
public interface KubeFedBuildFeign {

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
}
