package com.montasaf.Dto.Opportunity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
public class OpportunityForm {

	@NotNull(message = "Please select a department.")
	private Integer departmentId;

	@NotBlank(message = "Title is required.")
	@Size(max = 255, message = "Title must be at most 255 characters.")
	private String title;

	@NotBlank(message = "Description is required.")
	private String description;

	private String requirements;

	@NotBlank(message = "Location is required.")
	@Size(max = 255, message = "Location must be at most 255 characters.")
	private String location;

	@NotNull(message = "Duration is required.")
	@Min(value = 1, message = "Duration must be at least 1 week.")
	private Integer durationWeeks;

	@NotNull(message = "Start date is required.")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate startDate;

	@NotNull(message = "Application deadline is required.")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate applicationDeadline;

}
