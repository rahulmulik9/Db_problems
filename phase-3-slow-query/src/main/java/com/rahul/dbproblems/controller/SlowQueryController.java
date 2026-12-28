package com.rahul.dbproblems.controller;

import com.rahul.dbproblems.dto.EmployeeListResponse;
import com.rahul.dbproblems.service.SlowQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
public class SlowQueryController {

    private final SlowQueryService service;


    //http://localhost:8080/employees/search?email=user500000@test.com
    @GetMapping("/search")
    public EmployeeListResponse searchEmployeeByEmail(@RequestParam("email") String email) {
        return service.searchEmployeeByEmail(email);
        /*response
         *First time  = {"names":["Employee 500000"],"queries":1,"timeMs":730}
         *Second time  = {"names":["Employee 500000"],"queries":1,"timeMs":45}
         *Third time  = {"names":["Employee 500000"],"queries":1,"timeMs":35} */
    }

    /*
     * PHASE 3: Slow search by email
     *
     * URL: /employees/search?email=user500000@test.com
     *
     * Command (run before and after the index):
     * docker compose exec postgres psql -U postgres -d db_practice -c "explain analyze select * from employees where email = 'user500000@test.com';"
     *
     * 1) BEFORE INDEX
     *
     * Gather  (cost=1000.00..16518.43 rows=1 width=54) (actual time=51.078..54.768 rows=1 loops=1)
     *   Workers Planned: 2
     *   Workers Launched: 2
     *   ->  Parallel Seq Scan on employees  (cost=0.00..15518.33 rows=1 width=54) (actual time=39.379..46.570 rows=0 loops=3)
     *         Filter: ((email)::text = 'user500000@test.com'::text)
     *         Rows Removed by Filter: 333333
     * Planning Time: 0.417 ms
     * Execution Time: 54.856 ms
     *
     * Why slow: the whole table (10 lakh rows) is read to find 1 row.
     *
     * 2) ADD INDEX
     * docker compose exec postgres psql -U postgres -d db_practice -c "create index idx_employees_email on employees(email);"
     *
     * 3) AFTER INDEX
     *
     * Index Scan using idx_employees_email on employees  (cost=0.42..8.44 rows=1 width=54) (actual time=0.019..0.020 rows=1 loops=1)
     *   Index Cond: ((email)::text = 'user500000@test.com'::text)
     * Planning Time: 0.434 ms
     * Execution Time: 0.074 ms
     *
     * RESULT: 54.856 ms -> 0.074 ms (Seq Scan -> Index Scan)
     *
     * To reproduce the problem again:
     * docker compose exec postgres psql -U postgres -d db_practice -c "drop index idx_employees_email;"
     */






    //http://localhost:8080/employees/page?page=0
    //http://localhost:8080/employees/page?page=99999
    @GetMapping("/page")
    public EmployeeListResponse createSlowLastPageUsingOffset(@RequestParam("page") int page) {
        return service.createSlowLastPageUsingOffset(page);
        /*response
         *First time  = {"names":["Employee 1","Employee 2","Employee 3"...,"Employee 10"],"queries":1,"timeMs":446}  warmup call
         *Second time  =  {"names":["Employee 1","Employee 2","Employee 3"...,"Employee 10"],"queries":1,"timeMs":32}
         *Third time  =  {"names":["Employee 1","Employee 2","Employee 3"...,"Employee 10"],"queries":1,"timeMs":22} */

        /*response
         *First time  ={"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":447}   warmup call
         *Second time  = {"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":144}
         *Third time  = {"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":124}*/
    }
    /*
     * PROBLEM: Slow last page (OFFSET)
     * URL: /employees/page?page=99999
     *PS D:\Personal\Code\Db_problems\document> docker compose exec postgres psql -U postgres -d db_practice -c "explain analyze select * from employees where id > 999990 order by id limit 10;"
     * explain analyze select * from employees order by id offset 999990 limit 10;
     * Execution Time: 132.785 ms
     *
     * Why slow: reads 10,00,000 rows to return 10.
     * The index is used, but OFFSET still walks through all earlier rows.
     */





    //http://localhost:8080/employees/after?id=999990
    @GetMapping("/after")
    public EmployeeListResponse fixSlowLastPageUsingKeyset(@RequestParam("id") long id) {
        return service.fixSlowLastPageUsingKeyset(id);
        /*response
         *First time  ={"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":447}   warmup call
         *Second time  = {"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":22}
         *Third time  = {"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":19}*/
    }
    /*
     * FIX: Keyset pagination
     * URL: /employees/after?id=999990
     *
     * explain analyze select * from employees where id > 999990 order by id limit 10;
     * Execution Time: 0.037 ms
     *
     * Why fast: jumps directly to the id, no rows skipped.
     * API time: 19 ms (OFFSET was 124 ms)
     * Limitation: cannot jump directly to a page number.
     */


    //Difference in both the method One is called by pageable to get last 10 and another is called by count
    /*
     * OFFSET vs KEYSET (same 10 employees)
     *
     * PROBLEM: /employees/page?page=99999
     *   Controller: createSlowLastPageUsingOffset()
     *   Repository:  List<Employee> findAllByOrderById(Pageable pageable);
     *   offset 999990, reads 10,00,000 rows, 132.785 ms
     *
     * FIX: /employees/after?id=999990
     *   Controller: fixSlowLastPageUsingKeyset()
     *   Repository:  List<Employee> findTop10ByIdGreaterThanOrderById(Long id);
     *   where id > 999990, reads 10 rows, 0.037 ms
     *
     * Change: don't skip rows, start after the last id.
     */

    /*
     * WARM-UP: why is the first call slow?
     *
     * First call:  ~447 ms (OFFSET and keyset both)
     * Later calls: OFFSET 124-144 ms, keyset 19-22 ms
     *
     * The first call also does one-time work:
     * - Java loads classes and starts optimising the code
     * - Spring and Hibernate prepare things on first use
     * - A database connection may run the query for the first time
     * - PostgreSQL may read data from disk, later from memory
     *
     * Rule: ignore the first call, compare the 2nd or 3rd.
     */


}