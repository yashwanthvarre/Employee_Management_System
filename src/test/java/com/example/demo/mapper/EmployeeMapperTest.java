package com.example.demo.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.example.demo.dto.EmployeeCreateDTO;
import com.example.demo.dto.EmployeeDTO;
import com.example.demo.dto.EmployeeUpdateDTO;
import com.example.demo.model.Employee;

class EmployeeMapperTest {

	private final EmployeeMapper mapper = new EmployeeMapper();

	@Test
	void toDtoCopiesFields() {
		EmployeeDTO dto = mapper.toDto(new Employee("Ada", "Engineer"));
		assertThat(dto.getName()).isEqualTo("Ada");
		assertThat(dto.getRole()).isEqualTo("Engineer");
	}

	@Test
	void nullsMapToNull() {
		assertThat(mapper.toDto(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
	}

	@Test
	void toEntityCopiesFields() {
		Employee e = mapper.toEntity(new EmployeeCreateDTO("Grace", "Admiral"));
		assertThat(e.getName()).isEqualTo("Grace");
		assertThat(e.getRole()).isEqualTo("Admiral");
		assertThat(e.getId()).isNull();
	}

	@Test
	void updateEntityIgnoresNullFields() {
		Employee e = new Employee("Ada", "Engineer");
		mapper.updateEntity(new EmployeeUpdateDTO("Ada Lovelace", null), e);
		assertThat(e.getName()).isEqualTo("Ada Lovelace");
		assertThat(e.getRole()).isEqualTo("Engineer");
	}
}
