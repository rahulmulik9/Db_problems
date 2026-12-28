package com.rahul.dbproblems.repository;

import com.rahul.dbproblems.entity.Department;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    //Get all department simple query
    List<Department> findByIdLessThanEqualOrderById(Long id);

    // EntityGraph = load employees in the same query
    @EntityGraph(attributePaths = "employees")
    List<Department> findWithEmployeesByIdLessThanEqualOrderById(Long id);


    // JOIN FETCH = load employees, written inside the query
    @Query("""
    select d from Department d
    join fetch d.employees
    where d.id <= :limit
    order by d.id
    """)
    List<Department> findWithEmployeesUsingJoinFetch(@Param("limit") Long limit);
}