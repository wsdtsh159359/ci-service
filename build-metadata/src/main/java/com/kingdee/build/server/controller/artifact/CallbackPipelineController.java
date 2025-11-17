package com.kingdee.build.server.controller.artifact;

import com.kingdee.build.server.dto.CallbackPipelineSimpleDTO;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.service.CallbackPipelineService;
import com.kingdee.build.server.vo.DataResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping(value = "/callback")
@Api(tags = "回调PipelineAPI接口")
public class CallbackPipelineController {


    @Resource
    private CallbackPipelineService callbackPipelineService;

    @ApiOperation(value = "简单回调pipeline,不包含公共返回参数")
    @PostMapping(value = "/pipeline/withOutCommonParams")
    public DataResult withOutCommonParams(@RequestBody CallbackPipelineSimpleDTO dto)throws Exception
    {
        return callbackPipelineService.withOutCommonParams(dto);
    }


}
