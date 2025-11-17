package com.kingdee.build.server.service.impl;

import com.kingdee.build.server.dto.CallbackPipelineSimpleDTO;
import com.kingdee.build.server.dto.DevopsCallbackDTO;
import com.kingdee.build.server.service.CallbackPipelineService;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class CallbackPipelineServiceImpl implements CallbackPipelineService {

    @Resource
    private CommonUtil commonUtil;

    @Override
    public DataResult withOutCommonParams(CallbackPipelineSimpleDTO dto) throws Exception {
        DevopsCallbackDTO devopsCallbackDTO = new DevopsCallbackDTO();
        devopsCallbackDTO.setRunId(dto.getRunId());
        devopsCallbackDTO.setTaskId(dto.getTaskId());
        devopsCallbackDTO.setCommonParams(null);
        String state;
        if("Failed".equals(dto.getAggregateTasksStatus())){
            state="4";
        }else if("Succeeded".equals(dto.getAggregateTasksStatus())||"Completed".equals(dto.getAggregateTasksStatus())){
            state="3";
        }else if("None".equals(dto.getAggregateTasksStatus())){
            state="4";
        } else{
            state="2";
        }
        devopsCallbackDTO.setState(state);
        commonUtil.invokePipelineCallback(devopsCallbackDTO);
        return DataResultBuild.success();
    }
}

