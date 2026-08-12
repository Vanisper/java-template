package dev.omni.commons.core.model;

import lombok.Data;

@Data
public class QueryRequest<E> {
    private E filter;
    private String sortField = "id";
    private String sortDirection = "DESC";
}
