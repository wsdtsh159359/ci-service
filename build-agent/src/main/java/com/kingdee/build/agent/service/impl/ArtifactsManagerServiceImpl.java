package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.service.ArtifactsManagerService;
import com.kingdee.build.agent.toolchain.tekton.PublicCommonInterface;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.client.TektonClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class ArtifactsManagerServiceImpl implements ArtifactsManagerService {

    @Resource
    private PublicCommonInterface publicCommonInterface;


    @Resource
    private TektonClient tektonClient;

    @Override
    public DataResult updateLocalDev(String runId,String taskId,String domainName, String featureName) throws Exception {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(3).toLowerCase();
        String runName = new StringBuilder()
                .append(domainName)
                .append("-")
                .append("update-local")
                .append("-")
                .append(firstRandomStr)
                .append("-")
                .append(secondRandomStr)
                .toString();
        publicCommonInterface.updateLocalDev(runName,runId,taskId,tektonClient,domainName,featureName);
        return DataResultBuild.success();
    }
}
