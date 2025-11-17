package com.kingdee.custom.task.config;


import com.kingdee.custom.task.service.CustomScriptService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;

@Configuration
@EnableScheduling
public class StaticScheduleTask {


//    @Resource
//    private CustomScriptService cosmicBuildService;


  //  @Scheduled(cron = "0 0/30 * * * ?")
//    private void cleanCompleteCustomTaskJob(){
//        cosmicBuildService.cleanCompleteCustomTaskJob();
//    }




}
