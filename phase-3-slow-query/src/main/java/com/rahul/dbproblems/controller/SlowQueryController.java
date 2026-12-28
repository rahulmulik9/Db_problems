package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.dto.EmployeeListResponse;
import com.rahul.dbproblems.service.SlowQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
public class SlowQueryController {

    private final SlowQueryService service;

    @GetMapping("/search")
    public EmployeeListResponse searchEmployeeByEmail(@RequestParam("email") String email) {
        return service.searchEmployeeByEmail(email);
    }
}