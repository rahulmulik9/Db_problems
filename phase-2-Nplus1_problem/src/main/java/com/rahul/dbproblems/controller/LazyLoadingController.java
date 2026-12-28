package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.service.LazyLoadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/lazy")
public class LazyLoadingController {

    private final LazyLoadingService service;

    //http://localhost:8080/lazy/problem
    @GetMapping("/problem")
    public int createLazyInitializationException() {
        return service.createLazyInitializationException();
        /*Response
        * error 500, and the console shows LazyInitializationException
        * */
    }


    //http://localhost:8080/lazy/fix
    @GetMapping("/fix")
    public List<String> fixLazyInitializationException() {
        return service.fixLazyInitializationException();
    }
}