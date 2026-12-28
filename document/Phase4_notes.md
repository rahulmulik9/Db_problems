# Phase 4: When a fix creates a new problem

## 1. Pagination with a list

**Goal:** show 10 departments with their employees.

**Problem:** a join gives one row per employee, so a simple `LIMIT 10` would cut employees, not departments. The old Hibernate behaviour loads **everything** and cuts the page in Java.

**Note:** Hibernate 7.4 puts the limit in the SQL by itself. The problem method uses the hint `org.hibernate.limitInMemory` to show the old behaviour.

**Fix:** 2 queries: first the 10 department ids, then their data.

```java
// Problem
@Query("select d from Department d join fetch d.employees order by d.id")
@QueryHints(@QueryHint(name = "org.hibernate.limitInMemory", value = "true"))
List<Department> findDepartmentsWithEmployeesPagedInMemory(Pageable pageable);

// Fix
@Query("select d.id from Department d order by d.id")
List<Long> findDepartmentIdsForPage(Pageable pageable);

@Query("select d from Department d join fetch d.employees where d.id in :ids order by d.id")
List<Department> findDepartmentsWithEmployeesByIds(@Param("ids") List<Long> ids);
```

| URL | Method | Entities loaded (expected) | Queries | Time |
|---|---|---|---|---|
| `/pagination/problem` | `createInMemoryPaginationProblem()` | 10,10,000 | 1 | |
| `/pagination/fix` | `fixInMemoryPaginationWithTwoQueries()` | 1,010 | 2 | |

## 2. Loading too much

**Goal:** get the names of 1,00,000 employees.

**Problem:** we load all columns and create a full entity for each row.

**Fix:** DTO projection: select only the name.

```java
// Problem
@Query("select e from Employee e where e.department.id <= :limit")
List<Employee> findFullEmployeesByDepartmentIdUpTo(@Param("limit") Long limit);

// Fix
@Query("select new com.rahul.dbproblems.dto.EmployeeName(e.name) from Employee e where e.department.id <= :limit")
List<EmployeeName> findOnlyEmployeeNamesByDepartmentIdUpTo(@Param("limit") Long limit);
```

| URL | Method | Entities loaded (expected) | Queries | Time |
|---|---|---|---|---|
| `/projection/problem` | `createLoadingTooMuchProblem()` | 1,00,000 | 1 | |
| `/projection/fix` | `fixLoadingTooMuchWithProjection()` | 0 | 1 | |

## Remember

Fewer queries is not always better. Also check how many **rows and columns** each query loads.

## Questions for students

1. Why can't `LIMIT 10` on a join give 10 departments?
2. Why does the pagination fix need 2 queries?
3. Both projection URLs run 1 query. Why is one faster?