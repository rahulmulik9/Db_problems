package com.rahul.dbproblems.loader;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataLoader implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    @Override
    @Transactional   // all data or nothing
    public void run(ApplicationArguments args) {
        Long count = jdbc.queryForObject("select count(*) from departments", Long.class);
        if (count > 0) return;

        // ids must start from 1
        jdbc.execute("truncate employees, departments restart identity");

        jdbc.execute("""
            insert into departments (name)
            select case g when 1 then 'IT' when 2 then 'HR' when 3 then 'Sales'
                   else 'Department ' || g end
            from generate_series(1, 10000) g
            """);

        jdbc.execute("""
            insert into employees (name, email, salary, department_id)
            select 'Employee ' || g,
                   'user' || g || '@test.com',
                   30000 + (g % 50000),
                   (g - 1) / 100 + 1
            from generate_series(1, 1000000) g
            """);
    }
}