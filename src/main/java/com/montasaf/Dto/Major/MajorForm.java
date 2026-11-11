package com.montasaf.Dto.Major;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MajorForm {

	@NotBlank(message = "Name is required.")
	@Size(max = 255, message = "Name must be at most 255 characters.")
	private String name;

}
