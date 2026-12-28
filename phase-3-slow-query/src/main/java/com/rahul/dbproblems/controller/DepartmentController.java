package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.dto.DepartmentResponse;
import com.rahul.dbproblems.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService service;

    @GetMapping("/departments/{id}")
    public DepartmentResponse findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }
}