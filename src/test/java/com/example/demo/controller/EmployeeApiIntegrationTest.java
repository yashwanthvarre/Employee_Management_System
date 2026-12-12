package com.example.demo.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;

/** End-to-end through the web layer, service, JPA and an in-memory H2 database. */
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiIntegrationTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private EmployeeRepository repository;

	@BeforeEach
	void clean() {
		repository.deleteAll();
	}

	private Long seed(String name, String role) {
		return repository.save(new Employee(name, role)).getId();
	}

	private static String json(String name, String role) {
		return "{\"name\":\"" + name + "\",\"role\":\"" + role + "\"}";
	}

	@Test
	void createReturns201WithTheNewEmployee() throws Exception {
		mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(json("Ada", "Engineer")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", notNullValue()))
				.andExpect(jsonPath("$.name").value("Ada"))
				.andExpect(jsonPath("$.role").value("Engineer"));
	}

	@Test
	void createRejectsInvalidInputWithFieldErrors() throws Exception {
		mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(json("A", "")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.errors.name").value("Name must be 2-50 characters"))
				.andExpect(jsonPath("$.errors.role", notNullValue()));
	}

	@Test
	void createRejectsMalformedJson() throws Exception {
		mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content("{not json"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Malformed JSON request"));
	}

	@Test
	void listsAndFetchesEmployees() throws Exception {
		Long id = seed("Ada", "Engineer");
		seed("Grace", "Admiral");

		mvc.perform(get("/employees")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
		mvc.perform(get("/employees/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Ada"));
	}

	@Test
	void missingEmployeeIs404WithErrorBody() throws Exception {
		mvc.perform(get("/employees/{id}", 999))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Employee not found: 999"))
				.andExpect(jsonPath("$.path").value("/employees/999"));
	}

	@Test
	void nonNumericIdIs400NotServerError() throws Exception {
		mvc.perform(get("/employees/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Invalid value for 'id'"));
	}

	@Test
	void partialUpdateKeepsUnsentFields() throws Exception {
		Long id = seed("Ada", "Engineer");

		mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"Lead\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Ada"))
				.andExpect(jsonPath("$.role").value("Lead"));
	}

	@Test
	void updateRejectsBlankValues() throws Exception {
		Long id = seed("Ada", "Engineer");

		mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"   \"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").value("Name cannot be blank"));
	}

	@Test
	void updateOfMissingEmployeeIs404() throws Exception {
		mvc.perform(put("/employees/{id}", 999).contentType(MediaType.APPLICATION_JSON).content(json("Ada", "Eng")))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteReturns204ThenTheEmployeeIsGone() throws Exception {
		Long id = seed("Ada", "Engineer");

		mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
		mvc.perform(get("/employees/{id}", id)).andExpect(status().isNotFound());
	}

	@Test
	void deleteOfMissingEmployeeIs404() throws Exception {
		mvc.perform(delete("/employees/{id}", 999)).andExpect(status().isNotFound());
	}

	@Test
	void unknownPathIs404NotServerError() throws Exception {
		mvc.perform(get("/no-such-endpoint")).andExpect(status().isNotFound());
	}

	@Test
	void unsupportedMethodIs405NotServerError() throws Exception {
		mvc.perform(patch("/employees/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isMethodNotAllowed());
	}
}
