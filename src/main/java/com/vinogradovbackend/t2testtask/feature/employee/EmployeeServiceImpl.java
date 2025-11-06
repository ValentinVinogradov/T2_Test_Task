package com.vinogradovbackend.t2testtask.feature.employee;

import com.vinogradovbackend.t2testtask.shared.exception.EmployeeNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Map<Long, Employee> findAllByIds(Set<Long> employeeIds) {
        return employeeRepository.findAllByIdIn(employeeIds)
                .stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    public boolean existsById(Long employeeId) {
        return employeeRepository.existsById(employeeId);
    }

    public Employee getById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    public List<Employee> getAll() {
        return employeeRepository.findAll();
    }
}
