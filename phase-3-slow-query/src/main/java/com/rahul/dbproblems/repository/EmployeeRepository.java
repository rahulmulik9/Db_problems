package com.rahul.dbproblems.repository;

import com.rahul.dbproblems.entity.Employee;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByEmail(String email);

    List<Employee> findAllByOrderById(Pageable pageable);

    List<Employee> findTop10ByIdGreaterThanOrderById(Long id);
}