package com.rahul.dbproblems.dto;

public record PaginationResponse(int departments, int employees,
                                 long entitiesLoaded, long queries, long timeMs) {
}