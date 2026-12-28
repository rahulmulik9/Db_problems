package com.rahul.dbproblems.service;

import com.rahul.dbproblems.entity.Department;
import com.rahul.dbproblems.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LazyLoadingService {

    private final DepartmentRepository repository;

    // no @Transactional: session closes after findById
    public int createLazyInitializationException() {
        Department department = repository.findById(1L).orElseThrow();
        return department.getEmployees().size();   // error here
    }
}