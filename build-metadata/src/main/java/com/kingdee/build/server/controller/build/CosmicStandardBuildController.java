package com.kingdee.build.server.controller.build;
import com.kingdee.build.server.constant.TektonPipelineName;
import com.kingdee.build.server.dto.*;

import java.util.*;


import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.service.CosmicStandardBuildService;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author 高伟
 * @data 2022/4/7 16:05
 * @description
 **/
@RestController
@Api(tags = "苍穹标准产品构建")
@RequestMapping(value = "/cosmic/standard")
@Slf4j
public class CosmicStandardBuildController {

    @Resource
    private CosmicStandardBuildService cosmicStandardBuildService;

    @Resource
    private BuildAgentFeign buildAgentFeign;


    @ApiOperation(value = "启动苍穹平台应用构建")
    @PostMapping(value = "/bosAppBuild")
    public DataResult<String> bosAppBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO){
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(StringUtils.isBlank(appName)){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return appName.equals("bos-dev-platform")||appName.equals("nocode-dev-platform")?cosmicStandardBuildService.startBosClientBuild(devopsStartParamsDTO):cosmicStandardBuildService.startBosAppBuild(devopsStartParamsDTO);
    }

    @ApiOperation(value = "启动静态资源构建")
    @PostMapping(value = "/staticResourceBuild")
    public DataResult<String> staticResourceBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO){
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(StringUtils.isBlank(appName)){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return cosmicStandardBuildService.startStaticResourceBuild(devopsStartParamsDTO);
    }


    @ApiOperation(value = "启动苍穹平台应用编译")
    @PostMapping(value = "/bosAppCompile")
    public DataResult<String> bosAppCompile(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO){
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        if(StringUtils.isBlank(appName)){
            throw new RuntimeException("请求参数缺少appName,请仔细检查！");
        }
        return cosmicStandardBuildService.startBosAppCompile(devopsStartParamsDTO);
    }




    @ApiOperation(value = "启动星瀚业务标准应用构建")
    @PostMapping(value = "/bizAppBuild")
    public DataResult<String> startBizAppBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO) {
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        List<DepositoryInfos> depositoryInfos =  devopsStartParamsDTO.getDepositoryInfos();
        String template;
        boolean isJdk17Compile=false;
        if(appName.equals("bd-bd")){
            template = TektonPipelineName.BIZ_BD_BD_BUILD.getName();
            return cosmicStandardBuildService.startBizBdBdExtAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
        }else if(appName.equals("biz-bos-ext") && depositoryInfos != null && depositoryInfos.size() > 1){
            return cosmicStandardBuildService.startBizBosExtAppBuild(devopsStartParamsDTO);
        }else{
            template = TektonPipelineName.BIZ_GRADLE_BUILD.getName();
            return cosmicStandardBuildService.startBizAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
        }
    }


    @ApiOperation(value = "启动星瀚业务标准应用构建")
    @PostMapping(value = "/bizAppCompile")
    public DataResult<String> startBizAppCompile(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO) {
        String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
        String template ="";
        boolean isJdk17Compile=true;
        if(appName.equals("bd-bd")){
            template =  TektonPipelineName.BD_BD_JDK17_COMPILE.getName();
            return cosmicStandardBuildService.startBizBdBdExtAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
        }else{
            template = TektonPipelineName.BIZ_APP_JDK17_COMPILE.getName();
            return cosmicStandardBuildService.startBizAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
        }
    }


    @ApiOperation(value = "启动DMP应用自定义控件构建")
    @PostMapping(value = "/rmCoustomControlBuild")
    public DataResult<String> startRmCostomControlBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO) {
        return cosmicStandardBuildService.startRmCustomControlBuild(devopsStartParamsDTO);
    }


    @ApiOperation(value = "启动星瀚业务标准应用构建测试100应用并发")
    @PostMapping(value = "/bizAppBuild/test")
    public DataResult<String> startBizAppBuildTest() {
        Set<DevopsStartParamsDTO> list= BuildTest.getDevopsStartParamsDTOS();
        String template;
        boolean isJdk17Compile =false;
        for(int i=0;i<2;i++){
            for(DevopsStartParamsDTO devopsStartParamsDTO:list){
                String appName=devopsStartParamsDTO.getPipelineInfo().getAppName();
                if(appName.equals("bd-bd")){
                    template = TektonPipelineName.BIZ_BD_BD_BUILD.getName();
                    cosmicStandardBuildService.startBizBdBdExtAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
                }else if(appName.equals("biz-bos-ext")){
                    cosmicStandardBuildService.startBizBosExtAppBuild(devopsStartParamsDTO);
                }else{
                    template = TektonPipelineName.BIZ_GRADLE_BUILD.getName();
                    cosmicStandardBuildService.startBizAppBuild(devopsStartParamsDTO,template,isJdk17Compile);
                }
            }
        }
        return DataResultBuild.success();
    }




    @ApiOperation(value = "取消星瀚业务应用构建进程")
    @PostMapping(value = "/cancelBizAppBuildProcess")
    public DataResult cancelBizAppBuildProcess(@RequestBody CancelPipelineDto cancelPipelineDto) throws Exception {

        return cosmicStandardBuildService.cancelBizAppBuildProcess(cancelPipelineDto);
    }


    @ApiOperation(value = "查询星瀚业务应用构建状态信息")
    @PostMapping(value = "/queryBuildJobDetails")
    public DataResult<PipelineDetailsDTO> queryBuildJobDetails(@RequestBody CancelPipelineDto cancelPipelineDto) {
        return cosmicStandardBuildService.queryBuildJobDetails(cancelPipelineDto.getRunId(), cancelPipelineDto.getTaskId());
    }


    @ApiOperation(value = "删除Tekton运行流水线")
    @PostMapping(value = "/deleteTektonPipelineRun")
    public DataResult deleteTektonJob(
            @RequestBody DeleteTektonJobVo deleteTektonJobVo){
        return buildAgentFeign.deleteTektonJob(deleteTektonJobVo);
    }


    @ApiOperation(value = "上传历史开发依赖")
    @GetMapping(value = "/uploadHistoryDependcy/{patchVersion}/")
    public DataResult uploadHistoryDependency(@PathVariable(value = "patchVersion")String patchVersion){
        return buildAgentFeign.uploadHistoryDependency(patchVersion);
    }


    @ApiOperation(value = "启动星瀚业务第三方包构建")
    @PostMapping(value = "/bizTrdAppBuild")
    public DataResult<String> startBizTrdAppBuild(@RequestBody DevopsStartParamsDTO devopsStartParamsDTO) {
        return cosmicStandardBuildService.startBizTrdAppBuild(devopsStartParamsDTO);
    }

}
