package com.vinogradovbackend.t2testtask.feature.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsById(@NonNull Long id);

    Set<Employee> findAllByIdIn(Set<Long> ids);
}
