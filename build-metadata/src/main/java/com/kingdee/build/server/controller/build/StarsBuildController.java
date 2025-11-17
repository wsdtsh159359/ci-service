package com.kingdee.build.server.controller.build;


import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.service.StarsBuildService;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author 高伟
 * @data 2022/4/7 16:05
 * @description
 **/
@RestController
@Api(tags = "金蝶云·星辰应用产品构建")
@RequestMapping(value = "/stars")
@Slf4j
public class StarsBuildController {

    @Resource
    private StarsBuildService starsBuildService;


    @ApiOperation(value = "启动星辰应用构建")
    @PostMapping(value = "/appBuild")
    public DataResult<String> starsAppBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO)throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(appName==null){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return starsBuildService.appBuild(devopsStartParamsDTO);
    }


    @ApiOperation(value = "启动星辰前端构建")
    @PostMapping(value = "/frontBuild")
    public DataResult<String> starsFrontBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO)throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(appName==null){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return starsBuildService.frontBuild(devopsStartParamsDTO);
    }



}
