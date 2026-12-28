package com.rahul.dbproblems.service;

import com.rahul.dbproblems.dto.ProjectionResponse;
import com.rahul.dbproblems.repository.EmployeeRepository;
import com.rahul.dbproblems.util.QueryCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectionService {

    private final EmployeeRepository repository;
    private final QueryCounter queryCounter;

    @Transactional(readOnly = true)
    public ProjectionResponse createLoadingTooMuchProblem() {
        queryCounter.reset();
        long start = System.currentTimeMillis();
        int names = repository.findFullEmployeesByDepartmentIdUpTo(1000L).size();
        return buildResponse(names, start);
    }

    @Transactional(readOnly = true)
    public ProjectionResponse fixLoadingTooMuchWithProjection() {
        queryCounter.reset();
        long start = System.currentTimeMillis();
        int names = repository.findOnlyEmployeeNamesByDepartmentIdUpTo(1000L).size();
        return buildResponse(names, start);
    }

    private ProjectionResponse buildResponse(int names, long start) {
        long timeMs = System.currentTimeMillis() - start;
        return new ProjectionResponse(names,
                queryCounter.loadedEntities(), queryCounter.count(), timeMs);
    }
}