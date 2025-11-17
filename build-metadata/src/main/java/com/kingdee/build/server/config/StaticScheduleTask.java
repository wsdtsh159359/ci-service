package com.kingdee.build.server.config;


import com.kingdee.build.server.dao.DevopsCallbackDAO;
import com.kingdee.build.server.dto.DevopsCallbackDTO;
import com.kingdee.build.server.util.CommonUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.Resource;
import java.util.List;

@Configuration
@EnableScheduling
public class StaticScheduleTask {

    @Resource
    private DevopsCallbackDAO devopsCallbackDAO;
    @Resource
    private CommonUtil commonUtil;

    /**
     * 定时1分钟检测mongodb数据库中的异常请求，然后发送失败的构建服务回调请求
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    private void sendFailCallbackHttpRequest() throws Exception {
        List<DevopsCallbackDTO> list=devopsCallbackDAO.findLimitedList();
        if(list!=null&&list.size()>0){
            for (DevopsCallbackDTO dto:list) {
                commonUtil.invokePipelineCallback(dto);
            }
        }

    }
}
