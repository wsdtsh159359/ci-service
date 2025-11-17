package com.kingdee.build.agent.toolchain.tekton;

import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.Pipeline;

import java.util.List;

public interface ConstallationPipeline {

    /**
     * 创建bizBosExt构建pipeline模版
     * @param appNames
     * @param scmUrls
     * @return
     */
    Pipeline createBizBosExtPipeline(TektonClient tektonClient,String name, List<String>appNames, List<String> scmUrls);
}
