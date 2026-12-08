package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base for every typed response. Known fields are nullable members on the subclass. Anything the
 * API adds later is kept on the object where it appeared, and the top-level response also exposes
 * the full parsed JSON.
 */
public abstract class ApiModel {
    private final Map<String, JsonNode> additionalProperties = new LinkedHashMap<>();

    @JsonIgnore private JsonNode raw;

    /** Full parsed JSON for a top-level response. Null on nested objects and when unset. */
    @JsonIgnore
    public JsonNode getRaw() {
        return raw;
    }

    @JsonIgnore
    public void setRaw(JsonNode raw) {
        this.raw = raw;
    }

    /**
     * A field the SDK does not model, from this object (not from a nested object). Null when the
     * field was absent.
     */
    @JsonIgnore
    public JsonNode extra(String name) {
        return additionalProperties.get(name);
    }

    @JsonAnySetter
    public void putAdditionalProperty(String name, JsonNode value) {
        additionalProperties.put(name, value);
    }

    @JsonAnyGetter
    public Map<String, JsonNode> getAdditionalProperties() {
        return Collections.unmodifiableMap(additionalProperties);
    }
}
