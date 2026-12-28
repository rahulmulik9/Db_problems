package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.dto.LoadingResponse;
import com.rahul.dbproblems.service.NPlusOneService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/n-plus-one")
public class NPlusOneController {

    private final NPlusOneService service;

    @GetMapping("/problem")
    public LoadingResponse problem(@RequestParam("departments") long departments) {
        return service.createNPlusOneProblem(departments);
        /*Reply of this query
        * {"departments":100,"employees":10000,"queries":101,"timeMs":2278}
        * */
    }
}