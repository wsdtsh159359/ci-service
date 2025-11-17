package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.vo.DataResult;

public interface StarsBuildService {

    /**
     * 星辰应用构建
     * @param dto
     * @return
     */
    DataResult<String> appBuild(DevopsStartParamsDTO dto)throws Exception;


    /**
     * 星辰前端构建
     * @param dto
     * @return
     * @throws Exception
     */
    DataResult<String> frontBuild(DevopsStartParamsDTO dto)throws Exception;
}
