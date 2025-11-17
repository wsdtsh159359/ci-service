package com.kingdee.build.server.controller.artifact;

import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.service.ArtifactsManagerService;
import com.kingdee.build.server.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping(value = "/artifacts")
@Api(tags = "制品管理")
public class ArtifactsManagerController {

    @Resource
    private ArtifactsManagerService artifactsManagerService;

    @ApiOperation(value = "上传星辰通过质量门禁的制品信息到追溯系统")
    @PostMapping(value = "/stars/uploadToTrace")
    public DataResult starsUploadToTrace(@RequestBody DevopsStartParamsDTO dto) throws Exception {
        return artifactsManagerService.starsSuccessPatchUploadToTrace(dto);
    }


    @ApiOperation(value = "更新本地开发环境制品")
    @PostMapping(value = "/updateLocalDev")
    public DataResult updateLocalDev(@RequestBody DevopsStartParamsDTO dto){
        return artifactsManagerService.updateLocalDev(dto);
    }

    @ApiOperation(value = "获取星瀚依赖的苍穹版本")
    @PostMapping(value = "/getCosmicVersion")
    public DataResult<String> getCosmicVersion()throws Exception{
        return artifactsManagerService.getCosmicVersion();
    }

}
