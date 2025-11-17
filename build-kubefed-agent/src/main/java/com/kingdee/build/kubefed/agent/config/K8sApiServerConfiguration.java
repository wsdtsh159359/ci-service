package com.kingdee.build.kubefed.agent.config;


import com.kingdee.build.kubefed.agent.constant.K8sConfigConstant;
import io.fabric8.kubernetes.client.*;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import javax.annotation.Resource;

/**
*@author 高伟
*@data  2022/8/10 14:43
*@description K8S集群配置类
**/
@Configuration
@Slf4j
public class K8sApiServerConfiguration {

    @Resource
    private K8sConnectionProperties k8sConnectionProperties;

    @Bean
    @Scope(scopeName = ConfigurableBeanFactory.SCOPE_SINGLETON)
    public KubernetesClient masterK8sClient(){
        String masterUrL=k8sConnectionProperties.getConfig().get("master-context").getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get("master-context").getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withOauthToken(token)
                .withMasterUrl(masterUrL)
                .build();
        return new KubernetesClientBuilder().withConfig(config).build();
    }







}
