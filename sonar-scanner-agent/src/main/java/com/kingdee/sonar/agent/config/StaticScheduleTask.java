package com.kingdee.sonar.agent.config;


import com.kingdee.sonar.agent.service.CosmicSonarScannerService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;

@Configuration
@EnableScheduling
public class StaticScheduleTask {


    @Resource
    private CosmicSonarScannerService sonarScannerService;

    /**
     * 清理苍穹星瀚
     */
    @Scheduled(cron = "0 0/15 * * * ?")
    private void cleanCosmicPipelineRun(){
        System.out.println("删除已经完成的苍穹星瀚扫描Job");
        sonarScannerService.cleanCosmicCompleteJob();
    }

    /**
     * 清理星空旗舰
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    private void cleanStarryPipelineRun(){
        System.out.println("删除已经完成的星辰扫描Job");
        sonarScannerService.cleanStarryCompleteJob();
    }


}
