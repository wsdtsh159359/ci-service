package com.kingdee.build.kubefed.agent.kubefed.pipelinerun;


import com.kingdee.build.kubefed.agent.kubefed.spec.overrides.Overrides;
import com.kingdee.build.kubefed.agent.kubefed.spec.placement.Placement;

@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
@com.fasterxml.jackson.annotation.JsonPropertyOrder({"overrides","placement","template"})
@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.fasterxml.jackson.databind.JsonDeserializer.None.class)
public class FederatedPipelineRunSpec implements io.fabric8.kubernetes.api.model.KubernetesResource{

    @com.fasterxml.jackson.annotation.JsonProperty("overrides")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private java.util.List<Overrides> overrides;

    public java.util.List<Overrides> getOverrides() {
        return overrides;
    }

    public void setOverrides(java.util.List<Overrides> overrides) {
        this.overrides = overrides;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("placement")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private Placement placement;

    public Placement getPlacement() {
        return placement;
    }

    public void setPlacement(Placement placement) {
        this.placement = placement;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("template")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private FederatedPipelineRunTemplate federatedPipelineRunTemplate;

    public FederatedPipelineRunTemplate getTemplate() {
        return federatedPipelineRunTemplate;
    }

    public void setTemplate(FederatedPipelineRunTemplate federatedPipelineRunTemplate) {
        this.federatedPipelineRunTemplate = federatedPipelineRunTemplate;
    }
}
