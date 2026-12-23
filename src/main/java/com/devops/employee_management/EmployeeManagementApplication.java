package com.devops.employee_management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeeManagementApplication {

	public static void main(String[] args) {

		System.out.println("==================================");
		System.out.println("Employee Management Application");
		System.out.println("Application started successfully!");
		System.out.println("==================================");
		SpringApplication.run(EmployeeManagementApplication.class, args);
	}

}
