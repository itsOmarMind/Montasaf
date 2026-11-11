package com.montasaf.Dto.University;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UniversityForm {

	@NotBlank(message = "Name is required.")
	@Size(max = 255, message = "Name must be at most 255 characters.")
	private String name;

	@Size(max = 255, message = "City must be at most 255 characters.")
	private String city;

}
