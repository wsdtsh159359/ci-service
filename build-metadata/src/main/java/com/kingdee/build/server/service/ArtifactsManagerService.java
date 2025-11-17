package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.vo.DataResult;

public interface ArtifactsManagerService {

    /**
     * 星辰成功补丁上传追溯系统
     * @param devopsStartParamsDTO
     * @return
     * @throws Exception
     */
    DataResult starsSuccessPatchUploadToTrace(DevopsStartParamsDTO devopsStartParamsDTO)throws Exception;

    /**
     * 更新本地开发环境
     * @param dto
     * @return
     */
    DataResult updateLocalDev(DevopsStartParamsDTO dto);

    /**
     * 查询星瀚依赖的苍穹版本
     * @return
     */
    DataResult<String> getCosmicVersion() throws Exception;
}
