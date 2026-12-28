package com.rahul.dbproblems.dto;

import java.util.List;

public record EmployeeListResponse(List<String> names, long queries, long timeMs) {
}