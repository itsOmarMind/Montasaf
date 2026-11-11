package com.montasaf.Dto.Application;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationForm {

	// TODO: Replace this temporary field with the logged-in student once student login exists.
	@NotNull(message = "Please select a student.")
	private Integer studentId;

	@NotNull(message = "Please select an opportunity major.")
	private Integer opportunityMajorId;

}
