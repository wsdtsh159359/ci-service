package com.kingdee.build.server.controller.image;

import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "构建镜像")
@RequestMapping(value = "/image")
@Slf4j
public class BuildImageController {


    @Resource
    private BuildAgentFeign buildAgentFeign;
    @ApiOperation(value = "基于苍穹稳态补丁创建星瀚构建镜像")
    @PostMapping(value = "/emePatch/rebuild/{patchVersion}")
    public DataResult<String> buildXh(@PathVariable(value = "patchVersion")String patchVersion){

        return buildAgentFeign.emePatchReBuild(patchVersion);
    }



}
