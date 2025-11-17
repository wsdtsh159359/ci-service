package com.kingdee.build.server.controller.build;



import com.kingdee.build.server.dto.MavenMutiProjectParamsDTO;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 *@author 高伟
 *@data  2021/3/19 16:46
 *@description SpringCloud应用构建
 **/
@RestController
@Api(tags = "SpringCloud应用构建")
@RequestMapping(value = "/springcloud")
@Slf4j
public class SpringCloudAppBuildController {





    @Resource
    private BuildAgentFeign buildAgentFeign;

    @ApiOperation(value = "运行maven多模块Pipeline任务")
    @PostMapping(value = "/mavenMuti")
    public DataResult mavenMuti(@RequestBody MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO)throws Exception{
        return buildAgentFeign.mavenMuti(mavenMutiProjectParamsDTO);
    }








}
