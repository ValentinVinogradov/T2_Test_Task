package com.vinogradovbackend.t2testtask.feature.employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee1;
    private Employee employee2;

    @BeforeEach
    void setUp() {
        employee1 = new Employee();
        employee1.setId(1L);
        employee1.setFullName("Иван Иванов");

        employee2 = new Employee();
        employee2.setId(2L);
        employee2.setFullName("Петр Петров");
    }

    @Test
    @DisplayName("Should find employees by IDs")
    void testFindAllByIds() {
        Set<Long> ids = Set.of(1L, 2L);
        Set<Employee> employees = Set.of(employee1, employee2);

        when(employeeRepository.findAllByIdIn(ids)).thenReturn(employees);

        Map<Long, Employee> result = employeeService.findAllByIds(ids);

        assertThat(result).hasSize(2);
        assertThat(result.get(1L)).isEqualTo(employee1);
        assertThat(result.get(2L)).isEqualTo(employee2);

        verify(employeeRepository, times(1)).findAllByIdIn(ids);
    }

    @Test
    @DisplayName("Should handle empty ID set")
    void testFindAllByIds_EmptySet() {
        Set<Long> ids = Collections.emptySet();
        when(employeeRepository.findAllByIdIn(ids)).thenReturn(Collections.emptySet());

        Map<Long, Employee> result = employeeService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should return only found employees")
    void testFindAllByIds_PartialMatch() {
        Set<Long> ids = Set.of(1L, 2L, 999L);
        Set<Employee> employees = Set.of(employee1, employee2);

        when(employeeRepository.findAllByIdIn(ids)).thenReturn(employees);

        Map<Long, Employee> result = employeeService.findAllByIds(ids);

        assertThat(result).hasSize(2);
        assertThat(result.containsKey(999L)).isFalse();
    }
}
