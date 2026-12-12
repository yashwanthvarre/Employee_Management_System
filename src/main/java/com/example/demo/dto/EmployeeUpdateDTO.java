package com.example.demo.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class EmployeeUpdateDTO {
	// Optional on update (null = keep current value), but never blank when provided
	@Size(min = 2, max = 50, message = "Name must be 2-50 characters")
	@Pattern(regexp = ".*\\S.*", message = "Name cannot be blank")
	private String name;

	@Size(min = 2, max = 50, message = "Role must be 2-50 characters")
	@Pattern(regexp = ".*\\S.*", message = "Role cannot be blank")
	private String role;

	public EmployeeUpdateDTO() {
	}

	public EmployeeUpdateDTO(String name, String role) {
		this.name = name;
		this.role = role;
	}

	public String getName() {
		return name;
	}

	public String getRole() {
		return role;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setRole(String role) {
		this.role = role;
	}
}
