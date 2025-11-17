package com.kingdee.build.server.controller.build;

import com.kingdee.build.server.dao.BuildJdkVersionDAO;
import com.kingdee.build.server.dto.BuildJdkVersion;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import com.alibaba.fastjson.JSON;
/**
*@author
*@data  2024/11/25 14:53
*@description 苍穹系应用构建依赖Controller
**/
@RestController
@RequestMapping(value = "/buildjdk/version")
@Api(tags = "苍穹系应用构建依赖版本管理")
@Slf4j
public class BuildJdkVersionController {

    @Resource
    private BuildJdkVersionDAO  buildJdkVersionDAO;

     @PostMapping(value = "/update")
     @ApiOperation(value = "更新构建jdk配置")
     public DataResult updateVersionDependency(@RequestBody BuildJdkVersion buildJdkVersion,HttpServletRequest request){
         log.warn("开始更新构建jdk版本:");
         BuildJdkVersion dto=buildJdkVersionDAO.findByDomain(buildJdkVersion.getDomainName());
         if(dto!=null){
             log.warn("原jdk版本配置:"+dto.getJdkVersionConf());
             buildJdkVersionDAO.updateBuildJdkVersion(buildJdkVersion);
         }else{
             buildJdkVersionDAO.save(buildJdkVersion);
         }
         log.warn("要更新的jdk版本配置:"+buildJdkVersion.getJdkVersionConf());
         return DataResultBuild.success();
     }

    @PostMapping(value = "/queryByDomain/{domainName}")
    @ApiOperation(value = "查询构建jdk版本配置")
    public DataResult<String> queryJdkVersionByDomain(@PathVariable(value = "domainName") String  domainName){
        BuildJdkVersion dto=buildJdkVersionDAO.findByDomain(domainName);
        String jdkConf="";
        if(dto!=null){
            jdkConf = JSON.toJSONString(dto.getJdkVersionConf());
        }
        return DataResultBuild.success(jdkConf);
     }




}
