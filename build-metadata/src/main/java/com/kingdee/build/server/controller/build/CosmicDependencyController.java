package com.kingdee.build.server.controller.build;

import com.kingdee.build.server.dao.CosmicBuildImageVersionDAO;
import com.kingdee.build.server.dto.CosmicBuildImageVersion;
import com.kingdee.build.server.util.DateUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Date;

/**
*@author 高伟
*@data  2022/3/22 14:53
*@description 苍穹系应用构建依赖Controller
**/
@RestController
@RequestMapping(value = "/cosmicDependency/version")
@Api(tags = "苍穹系应用构建依赖版本管理")
@Slf4j
public class CosmicDependencyController {

    @Resource
    private CosmicBuildImageVersionDAO  cosmicBuildImageVersionDAO;

     @PostMapping(value = "/update")
     @ApiOperation(value = "更新构建依赖版本")
     public DataResult updateVersionDependency(@RequestBody CosmicBuildImageVersion cosmicBuildImageVersion,HttpServletRequest request){
         log.warn("开始更新构建镜像版本:");
         CosmicBuildImageVersion dto=cosmicBuildImageVersionDAO.findByDomainAndBranch(cosmicBuildImageVersion.getDomainName(),cosmicBuildImageVersion.getFeatureName());
         if(dto!=null){
             log.warn("原镜像版本:"+dto.getBuildImageVersion());
             cosmicBuildImageVersionDAO.updateBuildImageVersion(cosmicBuildImageVersion);
         }else{
             cosmicBuildImageVersionDAO.save(cosmicBuildImageVersion);
         }
         log.warn("要更新的镜像版本:"+cosmicBuildImageVersion.getBuildImageVersion());
         return DataResultBuild.success();
     }

    @PostMapping(value = "/queryByDomainAndBranch/{domainName}/{featureName}")
    @ApiOperation(value = "查询构建依赖版本")
    public DataResult<String> queryByDomainAndBranch(@PathVariable(value = "domainName") String  domainName,
                                                     @PathVariable(value = "featureName") String  featureName){


        CosmicBuildImageVersion dto=cosmicBuildImageVersionDAO.findByDomainAndBranch(domainName,featureName);
        return DataResultBuild.success(dto.getBuildImageVersion());
     }




}
