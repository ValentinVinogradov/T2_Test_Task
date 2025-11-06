package com.vinogradovbackend.t2testtask.shared.exception;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String message) {
        super(message);
    }

    public EmployeeNotFoundException(Long employeeId) {
        super("Employee with ID " + employeeId + " not found in database");
    }
}
