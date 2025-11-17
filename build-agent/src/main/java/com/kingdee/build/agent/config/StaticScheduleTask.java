package com.kingdee.build.agent.config;


import com.kingdee.build.agent.service.CosmicBuildService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;

@Configuration
@EnableScheduling
public class StaticScheduleTask {


    @Resource
    private CosmicBuildService cosmicBuildService;

    @Scheduled(cron = "0 0/30 * * * ?")
    private void cleanCompletePipelineBuildJob(){
        cosmicBuildService.cleanCompletePipelineBuildJob();
    }


    @Scheduled(cron = "0 0/30 * * * ?")
    private void cleanCompleteCustomTaskJob(){
        cosmicBuildService.cleanCompleteCustomTaskJob();
    }




}
