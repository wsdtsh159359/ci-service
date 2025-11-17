package com.kingdee.build.agent.config;

import org.jfrog.artifactory.client.Artifactory;
import org.jfrog.artifactory.client.ArtifactoryClientBuilder;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class ArtifactoryConfig {


    @Bean
    @Scope(scopeName = ConfigurableBeanFactory.SCOPE_SINGLETON)
    public Artifactory artifactory (){
        Artifactory artifactory = ArtifactoryClientBuilder.create()
                .setUrl("http://172.17.201.20:31064/artifactory")
                .setUsername("admin")
                .setPassword("KDd@41fDLqt*()168")
                .build();
        return artifactory;
    }
}
