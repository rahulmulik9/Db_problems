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


    //http://localhost:8080/employees/search?email=user500000@test.com
    @GetMapping("/search")
    public EmployeeListResponse searchEmployeeByEmail(@RequestParam("email") String email) {
        return service.searchEmployeeByEmail(email);
        /*response
         *First time  = {"names":["Employee 500000"],"queries":1,"timeMs":730}
         *Second time  = {"names":["Employee 500000"],"queries":1,"timeMs":45}
         *Third time  = {"names":["Employee 500000"],"queries":1,"timeMs":35} */

    }
}