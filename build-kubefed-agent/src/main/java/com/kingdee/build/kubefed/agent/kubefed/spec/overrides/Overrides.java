package com.kingdee.build.kubefed.agent.kubefed.spec.overrides;


import com.kingdee.build.kubefed.agent.kubefed.spec.overrides.ClusterOverrides;

@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
@com.fasterxml.jackson.annotation.JsonPropertyOrder({"clusterName","clusterOverrides"})
@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.fasterxml.jackson.databind.JsonDeserializer.None.class)
public class Overrides implements io.fabric8.kubernetes.api.model.KubernetesResource {

    @com.fasterxml.jackson.annotation.JsonProperty("clusterName")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private String clusterName;

    public String getClusterName() {
        return clusterName;
    }

    public void setClusterName(String clusterName) {
        this.clusterName = clusterName;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("clusterOverrides")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private java.util.List<ClusterOverrides> clusterOverrides;

    public java.util.List<ClusterOverrides> getClusterOverrides() {
        return clusterOverrides;
    }

    public void setClusterOverrides(java.util.List<ClusterOverrides> clusterOverrides) {
        this.clusterOverrides = clusterOverrides;
    }
}
