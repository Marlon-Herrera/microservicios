package com.example.inventory.jsonapi;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResourceObject(
        @NotNull String type,
        String id,
        Map<String, Object> attributes
) {}

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SingleResponse(ResourceObject data) {}

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListResponse(List<ResourceObject> data, Map<String, Object> meta) {}

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorObject(String status, String title, String detail) {}

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(List<ErrorObject> errors) {}
