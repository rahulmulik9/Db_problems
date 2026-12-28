package com.rahul.dbproblems.service;

import com.rahul.dbproblems.entity.Department;
import com.rahul.dbproblems.entity.Employee;
import com.rahul.dbproblems.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.rahul.dbproblems.entity.Employee;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LazyLoadingService {

    private final DepartmentRepository repository;

    // no @Transactional: session closes after findById
    public int createLazyInitializationException() {
        Department department = repository.findById(1L).orElseThrow();
        return department.getEmployees().size();   // error here
        /*findById(1L) opens a session, loads only the department, and closes it.
        employees is LAZY, so it holds an empty placeholder (proxy collection).
        getEmployees().size() tries to load them now.
        There is no open session, so Hibernate throws LazyInitializationException*/

    //Note : In the N+1 problem, @Transactional kept the session open, so it worked with extra queries.
    }


    // @Transactional keeps the session open until the method ends
    @Transactional(readOnly = true)
    public List<String> fixLazyInitializationException() {
        Department department = repository.findById(1L).orElseThrow();
        return department.getEmployees().stream()   // loads while session is open
                .map(Employee::getName)
                .toList();
    }
}