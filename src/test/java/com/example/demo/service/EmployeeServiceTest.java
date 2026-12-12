package com.example.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.EmployeeCreateDTO;
import com.example.demo.dto.EmployeeUpdateDTO;
import com.example.demo.exception.NotFoundException;
import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

	@Mock
	private EmployeeRepository repository;

	private EmployeeService service;

	@BeforeEach
	void setUp() {
		service = new EmployeeService(repository, new EmployeeMapper());
	}

	@Test
	void getAllReturnsEveryEmployee() {
		List<Employee> all = List.of(new Employee("Ada", "Engineer"), new Employee("Grace", "Admiral"));
		when(repository.findAll()).thenReturn(all);

		assertThat(service.getAll()).isEqualTo(all);
	}

	@Test
	void getByIdReturnsTheEmployee() {
		Employee ada = new Employee("Ada", "Engineer");
		when(repository.findById(1L)).thenReturn(Optional.of(ada));

		assertThat(service.getByIdOrThrow(1L)).isSameAs(ada);
	}

	@Test
	void getByIdThrowsWhenMissing() {
		when(repository.findById(42L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.getByIdOrThrow(42L))
				.isInstanceOf(NotFoundException.class)
				.hasMessage("Employee not found: 42");
	}

	@Test
	void createMapsAndSaves() {
		when(repository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

		Employee saved = service.create(new EmployeeCreateDTO("Ada", "Engineer"));

		assertThat(saved.getName()).isEqualTo("Ada");
		assertThat(saved.getRole()).isEqualTo("Engineer");
	}

	@Test
	void updateChangesOnlyProvidedFields() {
		Employee ada = new Employee("Ada", "Engineer");
		when(repository.findById(1L)).thenReturn(Optional.of(ada));
		when(repository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

		Employee updated = service.update(1L, new EmployeeUpdateDTO(null, "Lead Engineer"));

		assertThat(updated.getName()).isEqualTo("Ada");
		assertThat(updated.getRole()).isEqualTo("Lead Engineer");
	}

	@Test
	void updateThrowsWhenMissingAndDoesNotSave() {
		when(repository.findById(9L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.update(9L, new EmployeeUpdateDTO("X", "Y")))
				.isInstanceOf(NotFoundException.class);
		verify(repository, never()).save(any());
	}

	@Test
	void deleteRemovesAnExistingEmployee() {
		when(repository.existsById(1L)).thenReturn(true);

		service.delete(1L);

		verify(repository).deleteById(1L);
	}

	@Test
	void deleteThrowsWhenMissing() {
		when(repository.existsById(7L)).thenReturn(false);

		assertThatThrownBy(() -> service.delete(7L)).isInstanceOf(NotFoundException.class);
		verify(repository, never()).deleteById(any());
	}
}
