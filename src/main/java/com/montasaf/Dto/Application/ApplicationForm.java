package com.montasaf.Dto.Application;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationForm {

	// TODO: Replace this temporary field with the logged-in user.
	@NotNull(message = "Please select a student.")
	private Integer userId;

	@NotNull(message = "Please select an opportunity major.")
	private Integer opportunityMajorId;

}
