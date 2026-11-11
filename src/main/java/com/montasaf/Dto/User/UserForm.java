package com.montasaf.Dto.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// There is no role field: every new user is created as USER.
@Getter
@Setter
public class UserForm {

	@NotBlank(message = "Full name is required.")
	@Size(max = 255, message = "Full name must be at most 255 characters.")
	private String fullName;

	@NotBlank(message = "Email is required.")
	@Email(message = "Please enter a valid email address.")
	@Size(max = 255, message = "Email must be at most 255 characters.")
	private String email;

	@NotBlank(message = "Password is required.")
	private String password;

}
