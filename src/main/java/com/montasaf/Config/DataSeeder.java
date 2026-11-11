package com.montasaf.Config;

import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.UniversityRepository;
import com.montasaf.Repo.UserRepository;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

	private static final List<UniversitySeed> UNIVERSITIES = List.of(
			new UniversitySeed("University of Hail", "Hail"),
			new UniversitySeed("King Saud University", "Riyadh"),
			new UniversitySeed("King Abdulaziz University", "Jeddah"),
			new UniversitySeed("King Fahd University of Petroleum and Minerals", "Dhahran"),
			new UniversitySeed("King Khalid University", "Abha"),
			new UniversitySeed("Umm Al-Qura University", "Makkah"),
			new UniversitySeed("Qassim University", "Buraydah"),
			new UniversitySeed("Taibah University", "Madinah"),
			new UniversitySeed("Imam Abdulrahman Bin Faisal University", "Dammam"),
			new UniversitySeed("Jazan University", "Jazan"));

	private static final List<String> MAJORS = List.of(
			"Computer Science",
			"Information Technology",
			"Information Systems",
			"Software Engineering",
			"Cybersecurity",
			"Artificial Intelligence",
			"Data Science",
			"Civil Engineering",
			"Mechanical Engineering",
			"Electrical Engineering",
			"Chemical Engineering",
			"Industrial Engineering",
			"Computer Engineering",
			"Architectural Engineering");

	private static final String SUPER_ADMIN_NAME = "SUPER_ADMIN_NAME";
	private static final String SUPER_ADMIN_EMAIL = "SUPER_ADMIN_EMAIL";
	private static final String SUPER_ADMIN_PASSWORD = "SUPER_ADMIN_PASSWORD";

	private final UniversityRepository universityRepository;
	private final MajorRepository majorRepository;
	private final UserRepository userRepository;
	private final Environment environment;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Override
	public void run(ApplicationArguments args) {
		for (UniversitySeed seed : UNIVERSITIES) {
			if (!universityRepository.existsByName(seed.name())) {
				University university = new University();
				university.setName(seed.name());
				university.setCity(seed.city());
				universityRepository.save(university);
			}
		}

		for (String name : MAJORS) {
			if (!majorRepository.existsByName(name)) {
				Major major = new Major();
				major.setName(name);
				majorRepository.save(major);
			}
		}

		seedSuperAdmin();
	}

	/* Creates the first SUPER_ADMIN from environment variables if none exists. Problems are logged as
	  warnings so the app still starts. The password is never logged. */
	private void seedSuperAdmin() {
		if (userRepository.existsByRole(UserRole.SUPER_ADMIN)) {
			return;
		}

		String name = environment.getProperty(SUPER_ADMIN_NAME);
		String email = environment.getProperty(SUPER_ADMIN_EMAIL);
		String password = environment.getProperty(SUPER_ADMIN_PASSWORD);

		List<String> missing = Stream.of(SUPER_ADMIN_NAME, SUPER_ADMIN_EMAIL, SUPER_ADMIN_PASSWORD)
				.filter(variable -> !StringUtils.hasText(environment.getProperty(variable)))
				.toList();
		if (!missing.isEmpty()) {
			log.warn("No SUPER_ADMIN exists and it was not created because these environment variables are missing: {}",
					String.join(", ", missing));
			return;
		}
		if (userRepository.existsByEmailIgnoreCase(email.strip())) {
			log.warn("No SUPER_ADMIN exists and it was not created because a user with the email in {} already exists.",
					SUPER_ADMIN_EMAIL);
			return;
		}

		User superAdmin = new User();
		superAdmin.setFullName(name.strip());
		superAdmin.setEmail(email.strip());
		superAdmin.setPasswordHash(passwordEncoder.encode(password));
		superAdmin.setRole(UserRole.SUPER_ADMIN);
		superAdmin.setDepartment(null);

		try {
			userRepository.save(superAdmin);
			log.info("Created the SUPER_ADMIN account for {}.", superAdmin.getEmail());
		}
		catch (DataAccessException ex) {
			log.warn("The SUPER_ADMIN account could not be created: {}", ex.getMostSpecificCause().getMessage());
		}
	}

	private record UniversitySeed(String name, String city) {
	}

}
