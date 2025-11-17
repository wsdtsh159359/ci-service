package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.vo.DataResult;

public interface JdyBuildService {

    /**
     * 精斗云应用构建
     * @param dto
     * @return
     */
    DataResult<String> appBuild(DevopsStartParamsDTO dto)throws Exception;


    /**
     * 精斗云老业务应用构建
     * @param dto
     * @return
     */
    DataResult<String> oldAppBuild(DevopsStartParamsDTO dto)throws Exception;
    /**
     * 星辰前端构建
     * @param dto
     * @return
     * @throws Exception
     */
    DataResult<String> frontBuild(DevopsStartParamsDTO dto)throws Exception;
}
