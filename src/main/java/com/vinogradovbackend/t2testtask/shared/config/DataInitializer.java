package com.vinogradovbackend.t2testtask.shared.config;

import com.vinogradovbackend.t2testtask.feature.employee.Employee;
import com.vinogradovbackend.t2testtask.feature.employee.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Configuration
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    @Profile("dev")
    public CommandLineRunner initTestData(EmployeeRepository employeeRepository) {
        return args -> {
            log.info("Initializing test data...");

            List<Employee> employees = List.of(
                    createEmployee("Иван Иванов"),
                    createEmployee("Петр Петров"),
                    createEmployee("Мария Сидорова"),
                    createEmployee("Анна Козлова"),
                    createEmployee("Дмитрий Смирнов")
            );

            employeeRepository.saveAll(employees);

            log.info("Test data initialized: {} employees", employees.size());
        };
    }

    private static Employee createEmployee(String name) {
        Employee e = new Employee();
        e.setFullName(name);
        return e;
    }
}