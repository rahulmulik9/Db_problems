package com.rahul.dbproblems.service;

import com.rahul.dbproblems.dto.PaginationResponse;
import com.rahul.dbproblems.entity.Department;
import com.rahul.dbproblems.repository.DepartmentRepository;
import com.rahul.dbproblems.util.QueryCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaginationService {

    private final DepartmentRepository repository;
    private final QueryCounter queryCounter;

    @Transactional(readOnly = true)
    public PaginationResponse createInMemoryPaginationProblem() {
        queryCounter.reset();
        long start = System.currentTimeMillis();
        List<Department> list =
                repository.findDepartmentsWithEmployeesPagedInMemory(PageRequest.of(0, 10));
        return buildResponse(list, start);
    }

    @Transactional(readOnly = true)
    public PaginationResponse fixInMemoryPaginationWithTwoQueries() {
        queryCounter.reset();
        long start = System.currentTimeMillis();
        List<Long> ids = repository.findDepartmentIdsForPage(PageRequest.of(0, 10));
        List<Department> list = repository.findDepartmentsWithEmployeesByIds(ids);
        return buildResponse(list, start);
    }

    private PaginationResponse buildResponse(List<Department> list, long start) {
        int employees = list.stream().mapToInt(d -> d.getEmployees().size()).sum();
        long timeMs = System.currentTimeMillis() - start;
        return new PaginationResponse(list.size(), employees,
                queryCounter.loadedEntities(), queryCounter.count(), timeMs);
    }
}