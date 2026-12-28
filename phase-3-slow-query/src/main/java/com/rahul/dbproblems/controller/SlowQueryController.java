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
         *First time  = {"names":["Employee 1","Employee 2","Employee 3"...,"Employee 10"],"queries":1,"timeMs":446}
         *Second time  =  {"names":["Employee 1","Employee 2","Employee 3"...,"Employee 10"],"queries":1,"timeMs":32}
         *Third time  =  {"names":["Employee 1","Employee 2","Employee 3"...,"Employee 10"],"queries":1,"timeMs":22} */

        /*response
         *First time  ={"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":447}
         *Second time  = {"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":144}
         *Third time  = {"names":["Employee 999991","Employee 999992"..."Employee 1000000"],"queries":1,"timeMs":124}*/
    }
    /*
     * PROBLEM: Slow last page (OFFSET)
     * URL: /employees/page?page=99999
     *
     * explain analyze select * from employees order by id offset 999990 limit 10;
     *
     * Why slow: reads 10,00,000 rows to return 10.
     * The index is used, but OFFSET still walks through all earlier rows.
     */
}