package com.kingdee.custom.task.service.impl;

import com.kingdee.custom.task.config.K8sConnectionProperties;
import com.kingdee.custom.task.service.CommonServcie;
import com.kingdee.custom.task.vo.DataResultBuild;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.ParamSpec;
import io.fabric8.tekton.pipeline.v1beta1.Task;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
abstract class AbstractCommonService implements CommonServcie {

    @Resource
    private K8sConnectionProperties k8sConnectionProperties;
    @Override
    public String getCurrentDayUrl(String productType, String cloudName, String appName) {
        String runName = getRunName(productType, cloudName, appName);
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        return currentDayUrl;
    }

    @Override
    public String getRunName(String productType, String cloudName, String appName) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder().append(productType).append("-").append(cloudName).append("-").append(appName).append("-").append("build").append("-").append(firstRandomStr).append("-").append(secondRandomStr).toString();
        return runName;
    }

    /**
     * 从yaml中获取task
     * @param tektonClient
     * @param taskYaml
     * @return
     */
    @Override
    public Task getTaskFromYaml(TektonClient tektonClient, String taskYaml) {
        if (taskYaml == null || taskYaml.trim().isEmpty()) {
            return null;
        }

        InputStream yamlStream = new ByteArrayInputStream(
                taskYaml.getBytes(StandardCharsets.UTF_8)
        );
        Task task= tektonClient.v1beta1().tasks().load(yamlStream).item();
        return task;
    }

    /**
     * 解析出task名称
     * @param task
     * @return
     */
    @Override
    public String getTaskName(Task task) {
        String taskName="";
        if(task!=null){
            taskName = task.getMetadata().getName();
        }
        return taskName;
    }

    /**
     * 获取 Task 中所有 param 的 name
     * @param task Task 对象
     * @return 参数名称的 List
     */
    @Override
    public List<String> getTaskParamNames(Task task) {
        List<String> paramNames = new ArrayList<>();
        if (task == null || task.getSpec() == null || task.getSpec().getParams() == null) {
            return paramNames;
        }

        for (ParamSpec paramSpec : task.getSpec().getParams()) {
            paramNames.add(paramSpec.getName());
        }

        return paramNames;
    }

    /**
     * 内网k8s
     * @return
     */
//    @Override
//    public KubernetesClient getKubernetesClientIntranet() {
//        String masterUrL=k8sConnectionProperties.getConfig().get("test-context").getMasterUrl();
//        String token=k8sConnectionProperties.getConfig().get("test-context").getToken();
//        Config config = new ConfigBuilder()
//                .withTrustCerts(true)
//                .withOauthToken(token)
//                .withMasterUrl(masterUrL)
//                .build();
//        return new KubernetesClientBuilder().withConfig(config).build();
//    }
//
//    /**
//     * 外网k8s
//     * @return
//     */
//    @Override
//    public KubernetesClient getKubernetesClientExtranet() {
//        String masterUrL=k8sConnectionProperties.getConfig().get("extranet-context").getMasterUrl();
//        String token=k8sConnectionProperties.getConfig().get("extranet-context").getToken();
//        Config config = new ConfigBuilder()
//                .withTrustCerts(true)
//                .withOauthToken(token)
//                .withMasterUrl(masterUrL)
//                .build();
//        return new KubernetesClientBuilder().withConfig(config).build();
//    }


    @Override
    public KubernetesClient getKubernetesClient() {
        String context=k8sConnectionProperties.getOpenTest()?"test-context":"master-context";
        String masterUrL=k8sConnectionProperties.getConfig().get(context).getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get(context).getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withOauthToken(token)
                .withMasterUrl(masterUrL)
                .build();
        return new KubernetesClientBuilder().withConfig(config).build();
    }
}
