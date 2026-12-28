package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.dto.ProjectionResponse;
import com.rahul.dbproblems.service.ProjectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/projection")
public class ProjectionController {

    private final ProjectionService service;

    @GetMapping("/problem")
    public ProjectionResponse createLoadingTooMuchProblem() {
        return service.createLoadingTooMuchProblem();
    }

    @GetMapping("/fix")
    public ProjectionResponse fixLoadingTooMuchWithProjection() {
        return service.fixLoadingTooMuchWithProjection();
    }
}