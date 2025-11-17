package com.kingdee.build.kubefed.agent.config;


import com.kingdee.build.kubefed.agent.service.StarrySkyFlagShipBuildService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Configuration
@EnableScheduling
public class StaticScheduleTask {

    @Resource
    private StarrySkyFlagShipBuildService starrySkyFlagShipBuildService;

    @Scheduled(cron = "0 0/5 * * * ?")
    private void cleanXkqjPipelineRun(){
        starrySkyFlagShipBuildService.cleanCompletedPipelineRun();
    }
}
