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


    //http://localhost:8080/n-plus-one/problem?departments=100
    @GetMapping("/problem")
    public LoadingResponse problem(@RequestParam("departments") long departments) {
        return service.createNPlusOneProblem(departments);
        /*Reply of this query
        * {"departments":100,"employees":10000,"queries":101,"timeMs":2278}
        * */
    }


    //http://localhost:8080/n-plus-one/entity-graph?departments=100
    @GetMapping("/entity-graph")
    public LoadingResponse fixNPlusOneWithEntityGraph(@RequestParam("departments") long departments) {
        return service.fixNPlusOneWithEntityGraph(departments);
        /*Reply
        * {"departments":100,"employees":10000,"queries":1,"timeMs":1962}
        * */
    }


    //http://localhost:8080/n-plus-one/join-fetch?departments=100
    @GetMapping("/join-fetch")
    public LoadingResponse fixNPlusOneWithJoinFetch(@RequestParam("departments") long departments) {
        return service.fixNPlusOneWithJoinFetch(departments);
        /*Reply
        {"departments":100,"employees":10000,"queries":1,"timeMs":773}
        * */
    }
}