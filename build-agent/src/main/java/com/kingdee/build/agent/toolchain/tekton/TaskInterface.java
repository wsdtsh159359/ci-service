package com.kingdee.build.agent.toolchain.tekton;


import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.Task;

/**
 * Tekton task组件接口
 */
public interface TaskInterface {
    /**
     * 创建苍穹应用Task
     */
    Task createCosmicAppTask(TektonClient tkn,String buildTaskName)throws Exception;

    /**
     * 创建SpringCloud应用Task
     * @param tkn
     * @param buildTaskName
     * @return
     * @throws Exception
     */
    Task createSpringCloudAppTask(TektonClient tkn,String buildTaskName)throws Exception;


//    Task createSingleContainer(TektonClient tkn, CustomTaskRunDTO customTaskDTO);
}
