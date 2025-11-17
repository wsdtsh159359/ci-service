package com.kingdee.build.agent.controller.image;

import com.kingdee.build.agent.service.BuildImageService;
import com.kingdee.build.agent.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "构建镜像")
@RequestMapping(value = "/image")
@Slf4j
public class BuildImageController {

    @Resource
    private BuildImageService buildImageService;

    @ApiOperation(value = "苍穹稳态紧急补丁创建星瀚构建镜像")
    @PostMapping(value = "/emePatch/rebuild/{patchVersion}")
    public DataResult<String> emePatchReBuild(@PathVariable(value = "patchVersion")String patchVersion){
        return buildImageService.emePatchReBuild(patchVersion);
    }
}
