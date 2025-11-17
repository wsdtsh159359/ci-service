package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.CallbackPipelineSimpleDTO;
import com.kingdee.build.server.dto.DevopsCallbackDTO;
import com.kingdee.build.server.vo.DataResult;

public interface CallbackPipelineService {


    /**
     * 简单回调
     * @param dto
     * @return
     */
    DataResult withOutCommonParams(CallbackPipelineSimpleDTO dto) throws Exception;
}
