package com.vinogradovbackend.t2testtask.feature.employee;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface EmployeeService {
    Map<Long, Employee> findAllByIds(Set<Long> employeeIds);
    boolean existsById(Long employeeId);
    Employee getById(Long employeeId);
    List<Employee> getAll();
}
