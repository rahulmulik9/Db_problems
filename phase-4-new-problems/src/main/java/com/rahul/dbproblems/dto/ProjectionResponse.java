package com.rahul.dbproblems.dto;

public record ProjectionResponse(int names, long entitiesLoaded, long queries, long timeMs) {
}