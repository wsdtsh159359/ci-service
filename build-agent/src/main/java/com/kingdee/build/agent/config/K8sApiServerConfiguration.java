package com.kingdee.build.agent.config;


import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.tekton.client.TektonClient;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/**
*@author 高伟
*@data  2021/12/14 15:30
*@description
**/
@Configuration
public class K8sApiServerConfiguration {


    @Bean
    @Scope(scopeName = ConfigurableBeanFactory.SCOPE_SINGLETON)
    public KubernetesClient kubernetesClient(){
//        Config config = new ConfigBuilder()
//                .withTrustCerts(true)
//                .withMasterUrl("https://172.17.52.97:6443")
//                .withCaCertData("eyJhbGciOiJSUzI1NiIsImtpZCI6IkRxVW1YdjRRRnBEektYcjVCQi0tc1UwSndBN2hMQ3VGUWJoaVM1U0JjeTQifQ.eyJpc3MiOiJrdWJlcm5ldGVzL3NlcnZpY2VhY2NvdW50Iiwia3ViZXJuZXRlcy5pby9zZXJ2aWNlYWNjb3VudC9uYW1lc3BhY2UiOiJrdWJlLXN5c3RlbSIsImt1YmVybmV0ZXMuaW8vc2VydmljZWFjY291bnQvc2VjcmV0Lm5hbWUiOiJjaWNkLWJ1aWxkLWFkbWluLXRva2VuLTl3eGJrIiwia3ViZXJuZXRlcy5pby9zZXJ2aWNlYWNjb3VudC9zZXJ2aWNlLWFjY291bnQubmFtZSI6ImNpY2QtYnVpbGQtYWRtaW4iLCJrdWJlcm5ldGVzLmlvL3NlcnZpY2VhY2NvdW50L3NlcnZpY2UtYWNjb3VudC51aWQiOiI1NjBlNTc5NS1mMTEwLTRhZDAtOTk2Ni1mZDYwMjBiMWY2MzEiLCJzdWIiOiJzeXN0ZW06c2VydmljZWFjY291bnQ6a3ViZS1zeXN0ZW06Y2ljZC1idWlsZC1hZG1pbiJ9.lLI00e2A5bSp8_0GvoE5UX41tvwrtmptGxxHUzZRbMxwo4FJy1w84_X9s-twXv72kWWZ8RgBOVWYbDX5H1syWWin5-r7CDfasRDYpFBnxLkQiGpFpVOACogCGWSRhrWLDVBdfiAqztonDSgtjkOkMLOUdiMejZp-NYBUUZSZ4q-MblbNGKArZv5jqf4toCWiPhQRbBD1Si_JmeooaBGJmNcQH287Jj8Z5P-xadiGHFe0Y_XDhlkF3vjEWv8NJAugGHTEfifw32aqYdirpp__KyR2KzDR0E9DIGB6T1-8VQ9b8HR18ch4k-qhSWYX47zCGiB2Z7EkX1M-sz7SFnw0Sg")
//                .build();
        return new DefaultKubernetesClient();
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
