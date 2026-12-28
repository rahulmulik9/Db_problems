package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.dto.PaginationResponse;
import com.rahul.dbproblems.service.PaginationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pagination")
public class PaginationController {

    private final PaginationService service;

    @GetMapping("/problem")
    public PaginationResponse createInMemoryPaginationProblem() {
        return service.createInMemoryPaginationProblem();
    }

    @GetMapping("/fix")
    public PaginationResponse fixInMemoryPaginationWithTwoQueries() {
        return service.fixInMemoryPaginationWithTwoQueries();
    }
}