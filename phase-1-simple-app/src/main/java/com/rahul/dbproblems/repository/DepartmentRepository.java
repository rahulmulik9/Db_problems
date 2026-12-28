package com.rahul.dbproblems.repository;

import com.rahul.dbproblems.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}