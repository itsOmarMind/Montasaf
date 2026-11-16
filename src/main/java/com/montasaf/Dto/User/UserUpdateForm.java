package com.montasaf.Dto.User;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

// The editable part of an account. Password, role, department and createdAt are deliberately absent:
// they must never be changed through this form.
@Getter
@Setter
public class UserUpdateForm {

	@NotBlank(message = "Full name is required.")
	@Size(max = 255, message = "Full name must be at most 255 characters.")
	private String fullName;

	@NotBlank(message = "Email is required.")
	@Email(message = "Please enter a valid email address.")
	@Size(max = 255, message = "Email must be at most 255 characters.")
	private String email;

	@NotNull(message = "Please select a university.")
	private Integer universityId;

	@NotNull(message = "Please select a major.")
	private Integer majorId;

	@NotBlank(message = "University student number is required.")
	@Size(max = 255, message = "University student number must be at most 255 characters.")
	private String universityStudentNumber;

	@NotBlank(message = "National ID is required.")
	@Size(max = 255, message = "National ID must be at most 255 characters.")
	private String nationalId;

	@Size(max = 255, message = "Phone must be at most 255 characters.")
	private String phone;

	@DecimalMin(value = "0.00", message = "GPA must be between 0.00 and 5.00.")
	@DecimalMax(value = "5.00", message = "GPA must be between 0.00 and 5.00.")
	@Digits(integer = 1, fraction = 2, message = "GPA can have at most 2 decimal places.")
	private BigDecimal gpa;

}
