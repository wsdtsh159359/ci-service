package com.kingdee.build.agent.util;

import io.fabric8.tekton.pipeline.v1beta1.ArrayOrString;
import io.fabric8.tekton.pipeline.v1beta1.Param;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PipelineRunUtil {



    public static List<Param> getParamList(Map<String, String> params){
        List<Param> list=new ArrayList<>();
        params.forEach((key,value)->{
            list.add(new Param(key,new ArrayOrString(value)));
        });
        return list;
    }
}
