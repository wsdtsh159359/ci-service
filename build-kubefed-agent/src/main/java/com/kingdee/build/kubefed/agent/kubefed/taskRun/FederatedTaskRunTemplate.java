package com.kingdee.build.kubefed.agent.kubefed.taskRun;


import io.fabric8.tekton.pipeline.v1beta1.TaskRunSpec;

@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
@com.fasterxml.jackson.annotation.JsonPropertyOrder({"clusterSelector","clusters"})
@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.fasterxml.jackson.databind.JsonDeserializer.None.class)
public class FederatedTaskRunTemplate implements io.fabric8.kubernetes.api.model.KubernetesResource{
    @com.fasterxml.jackson.annotation.JsonProperty("spec")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private TaskRunSpec spec = new TaskRunSpec();

    public TaskRunSpec getSpec() {
        return spec;
    }

    public void setSpec(TaskRunSpec spec) {
        this.spec = spec;
    }
}
