package com.kingdee.build.kubefed.agent.kubefed.pipelinerun;


import io.fabric8.kubernetes.api.model.Namespaced;
import io.fabric8.kubernetes.client.CustomResource;

@io.fabric8.kubernetes.model.annotation.Version(value = "v1beta1" )
@io.fabric8.kubernetes.model.annotation.Group("types.kubefed.io")
public class FederatedPipelineRun extends CustomResource<FederatedPipelineRunSpec, FederatedPipelineRunStatus> implements Namespaced {
}
