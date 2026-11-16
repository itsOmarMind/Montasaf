package com.montasaf.Config;

import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.UniversityRepository;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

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
            "Aerospace Engineering",
            "Architectural Engineering",
            "Artificial Intelligence",
            "Biomedical Engineering",
            "Chemical Engineering",
            "Civil Engineering",
            "Cloud Computing",
            "Computer Engineering",
            "Computer Networks",
            "Computer Science",
            "Construction Engineering and Management",
            "Control and Instrumentation Engineering",
            "Cybersecurity",
            "Data Science",
            "Digital Forensics",
            "Electrical Engineering",
            "Electronics and Communications Engineering",
            "Environmental Engineering",
            "Game Development",
            "Geomatics Engineering",
            "Health Informatics",
            "Human-Computer Interaction",
            "Industrial Engineering",
            "Information Systems",
            "Information Technology",
            "Internet of Things",
            "Marine Engineering",
            "Materials Engineering",
            "Mechanical Engineering",
            "Mechatronics Engineering",
            "Mining Engineering",
            "Nuclear Engineering",
            "Petroleum Engineering",
            "Renewable Energy Engineering",
            "Robotics",
            "Software Engineering",
            "Systems Engineering");

    private final UniversityRepository universityRepository;
    private final MajorRepository majorRepository;

    @Override
    public void run(String... args) {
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
