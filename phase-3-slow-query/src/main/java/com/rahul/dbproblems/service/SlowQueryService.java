package com.rahul.dbproblems.service;

import com.rahul.dbproblems.dto.EmployeeListResponse;
import com.rahul.dbproblems.entity.Employee;
import com.rahul.dbproblems.repository.EmployeeRepository;
import com.rahul.dbproblems.util.QueryCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlowQueryService {

    private final EmployeeRepository repository;
    private final QueryCounter queryCounter;

    public EmployeeListResponse searchEmployeeByEmail(String email) {
        queryCounter.reset();
        long start = System.currentTimeMillis();

        List<Employee> list = repository.findByEmail(email);   // reads whole table without index

        long timeMs = System.currentTimeMillis() - start;
        List<String> names = list.stream().map(Employee::getName).toList();
        return new EmployeeListResponse(names, queryCounter.count(), timeMs);
    }


    public EmployeeListResponse createSlowLastPageUsingOffset(int page) {
        queryCounter.reset();
        long start = System.currentTimeMillis();

        // offset: database reads all earlier rows and throws them away
        List<Employee> list = repository.findAllByOrderById(PageRequest.of(page, 10));

        long timeMs = System.currentTimeMillis() - start;
        List<String> names = list.stream().map(Employee::getName).toList();
        return new EmployeeListResponse(names, queryCounter.count(), timeMs);
    }


    public EmployeeListResponse fixSlowLastPageUsingKeyset(long lastId) {
        queryCounter.reset();
        long start = System.currentTimeMillis();

        // keyset: jump directly to the id, no rows skipped
        List<Employee> list = repository.findTop10ByIdGreaterThanOrderById(lastId);

        long timeMs = System.currentTimeMillis() - start;
        List<String> names = list.stream().map(Employee::getName).toList();
        return new EmployeeListResponse(names, queryCounter.count(), timeMs);
    }
}