package com.rahul.dbproblems.repository;

import com.rahul.dbproblems.entity.Department;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByIdLessThanEqualOrderById(Long id);

    // EntityGraph = load employees in the same query
    @EntityGraph(attributePaths = "employees")
    List<Department> findWithEmployeesByIdLessThanEqualOrderById(Long id);
}