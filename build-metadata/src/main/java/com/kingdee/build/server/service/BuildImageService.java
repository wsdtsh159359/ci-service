package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.vo.DataResult;

public interface BuildImageService {

    /**
     * 创建星瀚构建镜像
     * @param patchVersion 补丁版本
     * @return
     */
    DataResult<String> createConstallation(String patchVersion);
}
