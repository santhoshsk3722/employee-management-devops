
package com.devops.employee_management.service;

import com.devops.employee_management.entity.Employee;
import com.devops.employee_management.repository.EmployeeRepository;
import com.devops.employee_management.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_shouldReturnEmployeeList() {

        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Arun Kumar");
        employee.setEmail("arun@example.com");
        employee.setDepartment("DevOps");
        employee.setSalary(45000.0);

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        List<Employee> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("Arun Kumar", result.get(0).getName());

        verify(employeeRepository).findAll();
    }

    @Test
    void getEmployeeById_shouldReturnEmployee() {

        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Arun Kumar");

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Employee result = employeeService.getEmployeeById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Arun Kumar", result.getName());
    }

    @Test
    void getEmployeeById_shouldThrowExceptionWhenNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.getEmployeeById(999L)
        );
    }

    @Test
    void createEmployee_shouldSaveEmployee() {

        Employee employee = new Employee();
        employee.setName("Arun Kumar");
        employee.setEmail("arun@example.com");

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        Employee result = employeeService.createEmployee(employee);

        assertEquals("Arun Kumar", result.getName());
        verify(employeeRepository).save(employee);
    }
}
