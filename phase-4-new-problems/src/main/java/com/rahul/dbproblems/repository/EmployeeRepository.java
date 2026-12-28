package com.rahul.dbproblems.repository;

import com.rahul.dbproblems.dto.EmployeeName;
import com.rahul.dbproblems.entity.Employee;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("select e from Employee e where e.department.id <= :limit")
    List<Employee> findFullEmployeesByDepartmentIdUpTo(@Param("limit") Long limit);

    @Query("""
        select new com.rahul.dbproblems.dto.EmployeeName(e.name)
        from Employee e where e.department.id <= :limit
        """)
    List<EmployeeName> findOnlyEmployeeNamesByDepartmentIdUpTo(@Param("limit") Long limit);
}