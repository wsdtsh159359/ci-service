package com.kingdee.build.kubefed.agent.kubefed.spec.placement;

import java.util.List;


@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
@com.fasterxml.jackson.annotation.JsonPropertyOrder({"clusterSelector","clusters"})
@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.fasterxml.jackson.databind.JsonDeserializer.None.class)
public class Placement implements io.fabric8.kubernetes.api.model.KubernetesResource{

    @com.fasterxml.jackson.annotation.JsonProperty("clusterSelector")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private ClusterSelector clusterSelector;

    public ClusterSelector getClusterSelector() {
        return clusterSelector;
    }

    public void setClusterSelector(ClusterSelector clusterSelector) {
        this.clusterSelector = clusterSelector;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("clusters")
    @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.SKIP)
    private java.util.List<Clusters> clusters;

    public java.util.List<Clusters> getClusters() {
        return clusters;
    }

    public void setClusters(List<Clusters> clusters) {
        this.clusters = clusters;
    }
}
