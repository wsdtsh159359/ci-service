package com.kingdee.build.server.controller.build;


import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.service.JdyBuildService;
import com.kingdee.build.server.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author
 * @data 2024/7/9 16:05
 * @description
 **/
@RestController
@Api(tags = "精斗云应用产品构建")
@RequestMapping(value = "/jdy")
@Slf4j
public class JdyBuildController {

    @Resource
    private JdyBuildService jdyBuildService;

    @ApiOperation(value = "启动精斗云应用构建")
    @PostMapping(value = "/appBuild")
    public DataResult<String> jdyAppBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO)throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(appName==null){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return jdyBuildService.appBuild(devopsStartParamsDTO);
    }

    @ApiOperation(value = "启动精斗云应用构建")
    @PostMapping(value = "/oldAppBuild")
    public DataResult<String> jdyOldAppBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO)throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(appName==null){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return jdyBuildService.oldAppBuild(devopsStartParamsDTO);
    }

    @ApiOperation(value = "启动精斗云应用前端构建")
    @PostMapping(value = "/frontBuild")
    public DataResult<String> starsFrontBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO)throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(appName==null){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return jdyBuildService.frontBuild(devopsStartParamsDTO);
    }


}
