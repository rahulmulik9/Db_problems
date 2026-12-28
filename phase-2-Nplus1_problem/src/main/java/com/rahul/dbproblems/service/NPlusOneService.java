package com.rahul.dbproblems.service;

import com.rahul.dbproblems.dto.LoadingResponse;
import com.rahul.dbproblems.entity.Department;
import com.rahul.dbproblems.repository.DepartmentRepository;
import com.rahul.dbproblems.util.QueryCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NPlusOneService {

    private final DepartmentRepository repository;
    private final QueryCounter queryCounter;

    @Transactional(readOnly = true)   // session stays open
    public LoadingResponse createNPlusOneProblem(long limit) {
        queryCounter.reset();
        long start = System.currentTimeMillis();

        List<Department> list = repository.findByIdLessThanEqualOrderById(limit);  // 1 query
        int employees = 0;
        for (Department d : list) {
            employees += d.getEmployees().size();   // 1 query per department
        }

        long timeMs = System.currentTimeMillis() - start;
        return new LoadingResponse(list.size(), employees, queryCounter.count(), timeMs);
    }


    @Transactional(readOnly = true)
    public LoadingResponse fixNPlusOneWithEntityGraph(long limit) {
        queryCounter.reset();
        long start = System.currentTimeMillis();

        List<Department> list = repository.findWithEmployeesByIdLessThanEqualOrderById(limit);  // 1 query
        int employees = 0;
        for (Department d : list) {
            employees += d.getEmployees().size();   // already loaded
        }

        long timeMs = System.currentTimeMillis() - start;
        return new LoadingResponse(list.size(), employees, queryCounter.count(), timeMs);
    }
}