package com.kingdee.build.server.service;


import com.kingdee.build.server.dto.CancelPipelineDto;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.dto.PipelineDetailsDTO;
import com.kingdee.build.server.vo.DataResult;

/**
 * @author 高伟
 * @data 2022/4/7 16:35
 * @description
 **/
public interface CosmicStandardBuildService {


    /**
     * 启动苍穹平台应用构建
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBosAppBuild(DevopsStartParamsDTO devopsStartParamsDTO);


    /**
     * 启动苍穹平台前端构建
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBosClientBuild(DevopsStartParamsDTO devopsStartParamsDTO);

    /**
     * 启动苍穹平台应用编译，只验证编译，不输出包
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBosAppCompile(DevopsStartParamsDTO devopsStartParamsDTO);

    /**
     * 启动静态资源构建
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startStaticResourceBuild(DevopsStartParamsDTO devopsStartParamsDTO);

    /**
     * 启动星瀚业务标准应用构建
     *
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBizAppBuild(DevopsStartParamsDTO devopsStartParamsDTO,String template,boolean isJdk17Compile);



    /**
     * 启动Dmp项目rm自定义控件构建
     *
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startRmCustomControlBuild(DevopsStartParamsDTO devopsStartParamsDTO);


    /**
     * 启动星瀚业务特殊应用biz-boe-ext构建
     *
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBizBosExtAppBuild(DevopsStartParamsDTO devopsStartParamsDTO);



    /**
     * 启动星瀚业务特殊应用bd-bd构建
     *
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBizBdBdExtAppBuild(DevopsStartParamsDTO devopsStartParamsDTO,String template,boolean isJdk17Compile);

    /**
     * 取消星瀚业务应用构建进程
     *
     * @param cancelPipelineDto
     * @return
     */
    DataResult cancelBizAppBuildProcess(CancelPipelineDto cancelPipelineDto) throws Exception;


    /**
     * 查询构建任务详情
     *
     * @param runId
     * @param taskId
     * @return
     */
    DataResult<PipelineDetailsDTO> queryBuildJobDetails(String runId, String taskId);

    /**
     * 星瀚业务第三方包构建
     * @param devopsStartParamsDTO
     * @return
     */
    DataResult<String> startBizTrdAppBuild(DevopsStartParamsDTO devopsStartParamsDTO);
}
