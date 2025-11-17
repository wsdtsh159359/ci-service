package com.kingdee.custom.task.config;

import io.fabric8.kubernetes.client.*;
import io.fabric8.tekton.client.TektonClient;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import javax.annotation.Resource;

@Configuration
public class K8sApiServerConfiguration {

    @Resource
    private K8sConnectionProperties k8sConnectionProperties;

    @Bean
    @Scope(scopeName = ConfigurableBeanFactory.SCOPE_SINGLETON)
    public KubernetesClient kubernetesClient(){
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

    /**
     * @Description
     * @param: tektonClient
     * @Return
     * @Exception
     **/
    @Bean
    @Scope(scopeName = ConfigurableBeanFactory.SCOPE_SINGLETON)
    public TektonClient tektonClient(KubernetesClient kubernetesClient) {
        TektonClient tektonClient=kubernetesClient.adapt(TektonClient.class);
        return tektonClient;
    }

}
