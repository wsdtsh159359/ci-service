package com.kingdee.build.kubefed.agent.kubefed.pipelinerun;


import io.fabric8.tekton.pipeline.v1beta1.PipelineRunSpec;

@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
@com.fasterxml.jackson.annotation.JsonPropertyOrder({"clusterSelector","clusters"})
@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.fasterxml.jackson.databind.JsonDeserializer.None.class)
public class FederatedPipelineRunTemplate implements io.fabric8.kubernetes.api.model.KubernetesResource{

    @com.fasterxml.jackson.annotation.JsonProperty("spec")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private PipelineRunSpec spec = new PipelineRunSpec();

    public PipelineRunSpec getSpec() {
        return spec;
    }

    public void setSpec(PipelineRunSpec spec) {
        this.spec = spec;
    }
}
