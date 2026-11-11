package com.montasaf.Dto.OpportunityMajor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OpportunityMajorForm {

	@NotNull(message = "Please select an opportunity.")
	private Integer opportunityId;

	@NotNull(message = "Please select a major.")
	private Integer majorId;

	@NotNull(message = "Seats count is required.")
	@Min(value = 1, message = "Seats count must be at least 1.")
	private Integer seatsCount;

}
