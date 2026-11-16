package com.montasaf.Controller.Auth;

import com.montasaf.Entity.User;
import com.montasaf.Repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class CurrentUserAdvice {

	private final UserRepository userRepository;

	// The login only keeps the email, so the name and role shown in the navbar are loaded here.
	// Null for visitors who are not logged in.
	@ModelAttribute("currentUser")
	public User currentUser(Authentication authentication) {
		if (authentication == null) {
			return null;
		}
		return userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
	}

}
