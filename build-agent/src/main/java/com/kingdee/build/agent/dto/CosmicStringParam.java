package com.kingdee.build.agent.dto;


import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.fabric8.kubernetes.api.model.KubernetesResource;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"name", "value"})
@JsonDeserialize(
        using = JsonDeserializer.None.class
)
public class CosmicStringParam implements KubernetesResource {

    @JsonProperty("name")
    private String name;
    @JsonProperty("value")
    private String value;

    public CosmicStringParam() {
    }

    public CosmicStringParam(String name, String value) {
        this.name = name;
        this.value = value;
    }

    @JsonProperty("name")
    public String getName() {
        return this.name;
    }

    @JsonProperty("name")
    public void setName(String name) {
        this.name = name;
    }

    @JsonProperty("value")
    public String getValue() {
        return this.value;
    }

    @JsonProperty("value")
    public void setValue(String value) {
        this.value = value;
    }




}
