package com.kingdee.build.agent.service;

import com.kingdee.build.agent.vo.DataResult;

public interface BuildImageService {

    DataResult<String> emePatchReBuild(String patchVersion);
}
