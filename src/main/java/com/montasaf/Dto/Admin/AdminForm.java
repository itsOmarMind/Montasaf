package com.montasaf.Dto.Admin;

import com.montasaf.Enums.AdminRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminForm {

	@NotBlank(message = "Full name is required.")
	@Size(max = 255, message = "Full name must be at most 255 characters.")
	private String fullName;

	@NotBlank(message = "Email is required.")
	@Email(message = "Please enter a valid email address.")
	@Size(max = 255, message = "Email must be at most 255 characters.")
	private String email;

	@NotBlank(message = "Password is required.")
	private String password;

	@NotNull(message = "Please select a role.")
	private AdminRole role;

	private Integer departmentId;

}
