package com.rahul.dbproblems.repository;

import com.rahul.dbproblems.entity.Department;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    @Query("select d from Department d join fetch d.employees order by d.id")
    @QueryHints(@QueryHint(name = "org.hibernate.limitInMemory", value = "true"))
    List<Department> findDepartmentsWithEmployeesPagedInMemory(Pageable pageable);

    @Query("select d.id from Department d order by d.id")
    List<Long> findDepartmentIdsForPage(Pageable pageable);

    @Query("select d from Department d join fetch d.employees where d.id in :ids order by d.id")
    List<Department> findDepartmentsWithEmployeesByIds(@Param("ids") List<Long> ids);
}