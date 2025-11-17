package com.kingdee.build.agent.service;

import com.kingdee.build.agent.vo.DataResult;

public interface ArtifactsManagerService {

    DataResult updateLocalDev(String runId,String taskId,String domainName,String featureName) throws Exception;

}
