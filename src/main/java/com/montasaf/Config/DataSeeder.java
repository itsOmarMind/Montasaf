package com.montasaf.Config;

import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.UniversityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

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

	private final UniversityRepository universityRepository;
	private final MajorRepository majorRepository;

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
	}

	private record UniversitySeed(String name, String city) {
	}

}
