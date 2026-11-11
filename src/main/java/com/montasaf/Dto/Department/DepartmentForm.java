package com.montasaf.Dto.Department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentForm {

	@NotBlank(message = "Name is required.")
	@Size(max = 255, message = "Name must be at most 255 characters.")
	private String name;

	private String description;

}
