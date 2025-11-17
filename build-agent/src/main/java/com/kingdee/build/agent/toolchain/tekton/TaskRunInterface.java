package com.kingdee.build.agent.toolchain.tekton;

import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;

import java.util.List;

public  interface TaskRunInterface {


    /**
     * 清理苍穹/星瀚构建工作空间
     * @param tkn
     * @param taskName
     * @param cloudName
     * @param appName
     * @param branch
     * @param buildNum
     */
    TaskRun cleanCosmicWorkSpace(TektonClient tkn,String taskName,String cloudName,String appName,String branch,String buildNum);

    /**
     * 通过名称查询
     * @param taskName
     * @return
     */
    TaskRun getByName(String nameSpace,String taskName);

    /**
     * 清理历史构建制品
     * @param serverId 制品库serverId(bos/fi/scm/hr/other/xk)
     * @param repositoryPath 仓库路径
     */
    void cleanHistoryBuildArtifacts(String serverId,String repositoryPath);

    /**
     * 通过task名称查询taskrun集合
     * @param taskName
     * @return
     */
    List<TaskRun>  listByTaskName(String nameSpace,String taskName);

    /**
     * 删除命名空间内的所有taskrun
     * @param nameSpace
     */
    void deleteAllInNs(String nameSpace);


}
