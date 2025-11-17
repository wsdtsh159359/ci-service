package com.kingdee.build.server.controller.build;


import com.kingdee.build.server.dto.AppCompileDTO;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.service.StarrySkyFlagShipBuildService;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author 高伟
 * @data 2022/4/7 16:05
 * @description
 **/
@RestController
@Api(tags = "星空旗舰应用产品构建")
@RequestMapping(value = "/starrySky/flagShip")
@Slf4j
public class StarrySkyFlagShipBuildController {

    @Resource
    private StarrySkyFlagShipBuildService starrySkyFlagShipBuildService;

    @ApiOperation(value = "启动星空旗舰应用构建")
    @PostMapping(value = "/appBuild")
    public DataResult<String> appBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO) throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        String template;
        boolean isJdk17Compile=false;
        if(appName.equals("bd-bd")){
             template = "starry-sky-flagship-bd-bd-build-pipeline";
        }else{
             template = "starry-sky-flagship-app-build-pipeline";
        }
        return starrySkyFlagShipBuildService.startBizAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
    }

    @ApiOperation(value = "启动星空旗舰应用编译")
    @PostMapping(value = "/appCompile")
    public DataResult<String> appCompile(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO) throws Exception{
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        String template;
        boolean isJdk17Compile=true;
        if(appName.equals("bd-bd")){
            template = "starry-sky-flagship-bd-bd-compile-pipeline";
        }else{
            template = "starry-sky-flagship-app-compile-pipeline";
        }
        return starrySkyFlagShipBuildService.startBizAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
    }

    @ApiOperation(value = "启动静态资源构建")
    @PostMapping(value = "/staticResourceBuild")
    public DataResult<String> staticResourceBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO){
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(StringUtils.isBlank(appName)){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return starrySkyFlagShipBuildService.startStaticResourceBuild(devopsStartParamsDTO);
    }

    @ApiOperation(value = "业务应用编译期单元测试编译接口")
    @PostMapping(value = "/appCompile4unitTest")
    public DataResult<String> appCompile4unitTest(@RequestBody AppCompileDTO appCompileDTO) throws Exception{
        String appName=appCompileDTO.getAppName();
        String template;
        if(appName.equals("bd-bd")){
            template = "starry-sky-flagship-bd-bd-build-pipeline";
        }else{
            template = "starry-sky-flagship-app-compile-unittest-pipeline";
        }
        return starrySkyFlagShipBuildService.startBizAppCompile4UniteTest(appCompileDTO,template);
    }


    @GetMapping(value = "/createSmokeCloudContainer")
    @ApiOperation(value = "新增应用创建冒烟云容器")
    public DataResult newAppCreateSmokeCloudContainer(@RequestParam(value = "cloudName")String cloudName,@RequestParam(value = "appName")String appName){
        return starrySkyFlagShipBuildService.newAppCreateSmokeCloudContainer(cloudName,appName);
    }




    @ApiOperation(value = "删除全部构建流水线")
    @GetMapping(value = "/deleteAll")
    public DataResult deleteAll()
    {
        starrySkyFlagShipBuildService.deleteAll();
        return DataResultBuild.success();
    }


    @ApiOperation(value = "按名称删除构建流水线")
    @GetMapping(value = "/delete/{runName}")
    public DataResult<Boolean> delete(
            @PathVariable(value = "runName") String runName)
    {
        return starrySkyFlagShipBuildService.delete(runName);
    }
}
