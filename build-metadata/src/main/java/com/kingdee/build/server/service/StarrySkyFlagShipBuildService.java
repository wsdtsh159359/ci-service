package com.kingdee.build.server.service;

import com.kingdee.build.server.dto.AppCompileDTO;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.vo.DataResult;

public interface StarrySkyFlagShipBuildService {


    /**
     * 启动星空旗舰应用构建
     *
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBizAppBuild(DevopsStartParamsDTO devopsStartParamsDTO,String template,boolean isJdk17Compile)throws Exception;


    /**
     * 启动静态资源构建
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startStaticResourceBuild(DevopsStartParamsDTO devopsStartParamsDTO);


    /**
     * 启动星空旗舰应用编译期单元测试服务编译接口
     * @param appCompileDTO
     * @return
     */
    DataResult<String> startBizAppCompile4UniteTest(AppCompileDTO appCompileDTO , String template)throws Exception;

    /**
     * 新增应用创建冒烟云容器
     * @param cloudName
     * @param appName
     * @return
     */
    DataResult newAppCreateSmokeCloudContainer(String cloudName,String appName);

    /**
     * 按名称删除流水线
     * @return
     */
    DataResult<Boolean> delete(String runName);


    void deleteAll();

}
