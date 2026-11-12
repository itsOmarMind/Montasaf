package com.montasaf.Service.User;

import com.montasaf.Dto.Auth.RegisterForm;
import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Exception.EmailAlreadyInUseException;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.UniversityRepository;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InsertUserService {

	private final UserRepository userRepository;
	private final UniversityRepository universityRepository;
	private final MajorRepository majorRepository;
	private final PasswordEncoder passwordEncoder;

	// Every new user is a USER (a student) with no department. Admin roles are never granted here.
	@Transactional
	public User registerUser(RegisterForm form) {
		// Emails are stored in lowercase because login looks them up in lowercase.
		String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new EmailAlreadyInUseException("Email is already in use!");
		}

		University university = universityRepository.findById(form.getUniversityId())
				.orElseThrow(() -> new StudentFormException("universityId", "The selected university does not exist."));
		Major major = majorRepository.findById(form.getMajorId())
				.orElseThrow(() -> new StudentFormException("majorId", "The selected major does not exist."));

		String nationalId = form.getNationalId().strip();
		if (userRepository.existsByNationalId(nationalId)) {
			throw new StudentFormException("nationalId", "A user with this national ID already exists.");
		}

		User user = new User();
		user.setFullName(form.getFullName().strip());
		user.setEmail(email);
		user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
		user.setRole(UserRole.USER);
		user.setDepartment(null);
		user.setUniversity(university);
		user.setMajor(major);
		user.setUniversityStudentNumber(form.getUniversityStudentNumber().strip());
		user.setNationalId(nationalId);
		user.setPhone(StringUtils.hasText(form.getPhone()) ? form.getPhone().strip() : null);
		user.setGpa(form.getGpa());

		return userRepository.save(user);
	}

}
