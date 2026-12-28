package com.rahul.dbproblems.service;

import com.rahul.dbproblems.dto.DepartmentResponse;
import com.rahul.dbproblems.entity.Department;
import com.rahul.dbproblems.repository.DepartmentRepository;
import com.rahul.dbproblems.util.QueryCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repository;
    private final QueryCounter queryCounter;

//    public DepartmentResponse findById(Long id) {
//        Department d = repository.findById(id).orElseThrow();
//        return new DepartmentResponse(d.getId(), d.getName());
//    }

    public DepartmentResponse findById(Long id) {
        queryCounter.reset();
        long start = System.currentTimeMillis();

        Department d = repository.findById(id).orElseThrow();   // goes to the database

        long timeMs = System.currentTimeMillis() - start;
        return new DepartmentResponse(d.getId(), d.getName(), queryCounter.count(), timeMs);
    }
}