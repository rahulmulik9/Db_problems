# db-practice: Why database code becomes slow

Data: 10,000 departments, 10,00,000 employees (100 per department).

## Run

1. `docker compose up -d` (PostgreSQL on port 5433, database `db_practice`)
2. Start the Spring Boot app of one phase (the first start creates the data).
3. Open the URL on `http://localhost:8080`.

## 1. N+1 problem

**Problem:** 1 query loads the departments, then 1 query per department loads its employees.
**Why:** `employees` is LAZY, so it loads only when used.
**Fix:** load departments and employees in one query.

| URL | Method | Queries |
|---|---|---|
| `/n-plus-one/problem?departments=100` | `createNPlusOneProblem()` | 101 |
| `/n-plus-one/entity-graph?departments=100` | `fixNPlusOneWithEntityGraph()` | 1 |
| `/n-plus-one/join-fetch?departments=100` | `fixNPlusOneWithJoinFetch()` | 1 |

```java
// Problem
List<Department> findByIdLessThanEqualOrderById(Long id);
d.getEmployees().size();   // 1 query per department

// Fix 1: annotation (left join)
@EntityGraph(attributePaths = "employees")
List<Department> findWithEmployeesByIdLessThanEqualOrderById(Long id);

// Fix 2: inside the query (inner join: skips departments with no employees)
@Query("select d from Department d join fetch d.employees where d.id <= :limit order by d.id")
List<Department> findWithEmployeesUsingJoinFetch(@Param("limit") Long limit);
```

## 2. LazyInitializationException

**Problem:** employees are used after the session is closed.
**Why:** no `@Transactional`, and `open-in-view: false`.
**Fix:** `@Transactional` keeps the session open until the method ends.

| URL | Method | Result |
|---|---|---|
| `/lazy/problem` | `createLazyInitializationException()` | Error 500 |
| `/lazy/fix` | `fixLazyInitializationException()` | 100 names |

```java
// Problem: no @Transactional
Department d = repository.findById(1L).orElseThrow();
d.getEmployees().size();   // error

// Fix
@Transactional(readOnly = true)
public List<String> fixLazyInitializationException() {
    return repository.findById(1L).orElseThrow()
            .getEmployees().stream().map(Employee::getName).toList();
}
```

## 3. Slow search by email

**Problem:** no index, so the whole table is read.
**Fix:** add an index. The Java code does not change.
**URL:** `/employees/search?email=user500000@test.com`

```java
List<Employee> findByEmail(String email);
```

```sql
explain analyze select * from employees where email = 'user500000@test.com';
create index idx_employees_email on employees(email);
drop index idx_employees_email;   -- to reproduce the problem
```

| | Before | After |
|---|---|---|
| Scan | Parallel Seq Scan | Index Scan |
| DB time | 54.856 ms | 0.074 ms |

## 4. Slow last page

**Problem:** `OFFSET` reads all earlier rows and throws them away.
**Fix:** keyset pagination: start after the last id.

| URL | Method | Rows read | DB time |
|---|---|---|---|
| `/employees/page?page=99999` | `createSlowLastPageUsingOffset()` | 10,00,000 | 132.785 ms |
| `/employees/after?id=999990` | `fixSlowLastPageUsingKeyset()` | 10 | 0.037 ms |

```java
// Problem: OFFSET
List<Employee> findAllByOrderById(Pageable pageable);

// Fix: keyset
List<Employee> findTop10ByIdGreaterThanOrderById(Long id);
```

```sql
explain analyze select * from employees order by id offset 999990 limit 10;
explain analyze select * from employees where id > 999990 order by id limit 10;
```

**Limitation:** keyset cannot jump directly to a page number.

## Warm-up call

The first call is slow (about 447 ms) because of one-time work: Java loading classes, Hibernate preparing, and data not yet cached. Ignore it and compare the 2nd or 3rd call.

## Remember

- N+1: too many queries
- Lazy exception: loading too late
- Slow query: one query reading too much
- Don't index every column: indexes use space and slow down inserts and updates

## Questions for students

1. Which line goes to the database?
2. In N+1, what is N?
3. Why does `/lazy/problem` fail, but `/n-plus-one/problem` works?
4. What does `Seq Scan` mean?
5. When can we not use keyset pagination?