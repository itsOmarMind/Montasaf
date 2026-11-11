package com.montasaf.Service.User;

import com.montasaf.Dto.User.UserForm;
import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsertUserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	// Every new user is a USER with no department. Admin roles are never granted here.
	@Transactional
	public User insert(UserForm form) {
		String email = form.getEmail().strip();
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw duplicateEmail();
		}

		User user = new User();
		user.setFullName(form.getFullName().strip());
		user.setEmail(email);
		user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
		user.setRole(UserRole.USER);
		user.setDepartment(null);

		try {
			return userRepository.save(user);
		}
		catch (DataIntegrityViolationException ex) {
			// Another request may have saved the same email after the check above. The failed
			// insert aborts this transaction, so the check cannot be repeated here.
			throw duplicateEmail();
		}
	}

	private StudentFormException duplicateEmail() {
		return new StudentFormException("email", "A user with this email already exists.");
	}

}
