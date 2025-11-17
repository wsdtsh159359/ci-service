package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.service.BuildImageService;
import com.kingdee.build.agent.toolchain.tekton.PublicCommonInterface;
import com.kingdee.build.agent.util.CommonUtil;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class BuildImageServiceImpl implements BuildImageService {


    @Resource
    private PublicCommonInterface publicCommonInterface;


    @Resource
    private TektonClient tektonClient;
    @Override
    public DataResult<String> emePatchReBuild(String patchVersion) {
        String runName = CommonUtil.getRunName("rebuild");
        PipelineRun run=publicCommonInterface.emePatchRebuildImage(runName,patchVersion,tektonClient);
        return run!=null? DataResultBuild.success():DataResultBuild.fail("苍穹稳态紧急补丁重构星瀚构建镜像失败");
    }
}
