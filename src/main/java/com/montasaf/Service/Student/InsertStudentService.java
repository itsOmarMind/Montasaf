package com.montasaf.Service.Student;

import com.montasaf.Dto.Student.StudentForm;
import com.montasaf.Entity.Student;
import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.StudentRepository;
import com.montasaf.Repo.UniversityRepository;
import com.montasaf.Service.StudentFormException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InsertStudentService {

	private final StudentRepository studentRepository;
	private final UniversityRepository universityRepository;
	private final MajorRepository majorRepository;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public Student insert(StudentForm form) {
		University university = universityRepository.findById(form.getUniversityId())
				.orElseThrow(() -> new StudentFormException("universityId", "The selected university does not exist."));
		Major major = majorRepository.findById(form.getMajorId())
				.orElseThrow(() -> new StudentFormException("majorId", "The selected major does not exist."));

		String nationalId = form.getNationalId().strip();
		String email = form.getEmail().strip();
		rejectDuplicates(nationalId, email);

		Student student = new Student();
		student.setUniversity(university);
		student.setMajor(major);
		student.setUniversityStudentNumber(form.getUniversityStudentNumber().strip());
		student.setNationalId(nationalId);
		student.setFullName(form.getFullName().strip());
		student.setEmail(email);
		student.setPhone(StringUtils.hasText(form.getPhone()) ? form.getPhone().strip() : null);
		student.setGpa(form.getGpa());
		student.setPasswordHash(passwordEncoder.encode(form.getPassword()));

		try {
			return studentRepository.save(student);
		}
		catch (DataIntegrityViolationException ex) {
			// Another request may have saved the same values after the check above.
			rejectDuplicates(nationalId, email);
			throw new StudentFormException(null, "The student could not be saved. Please check the values and try again.");
		}
	}

	private void rejectDuplicates(String nationalId, String email) {
		if (studentRepository.existsByNationalId(nationalId)) {
			throw new StudentFormException("nationalId", "A student with this national ID already exists.");
		}
		if (studentRepository.existsByEmail(email)) {
			throw new StudentFormException("email", "A student with this email already exists.");
		}
	}

}
