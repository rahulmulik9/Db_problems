package com.rahul.dbproblems.dto;

public record LoadingResponse(int departments, int employees, long queries, long timeMs) {
}