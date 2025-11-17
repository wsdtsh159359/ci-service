package com.kingdee.custom.task.service;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.Task;

import java.util.List;

public interface CommonServcie<R> {
    String getCurrentDayUrl(String productType,String cloudName,String appName);


    String getRunName(String productType,String cloudName,String appName);

    String getTaskName(Task task);

    Task getTaskFromYaml(TektonClient tektonClient,String taskYaml);

    List<String> getTaskParamNames(Task task);

    /**
     * 内网k8s
     * @return
     */
    //KubernetesClient getKubernetesClientIntranet();

    /**
     * 外网k8s
     * @return
     */
    //KubernetesClient getKubernetesClientExtranet();

    KubernetesClient getKubernetesClient();


}
