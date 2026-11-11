package com.montasaf.Service.Student;

import com.montasaf.Dto.Student.StudentForm;
import com.montasaf.Dto.User.UserForm;
import com.montasaf.Entity.Student;
import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Entity.User;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.StudentRepository;
import com.montasaf.Repo.UniversityRepository;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.User.InsertUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InsertStudentService {

	private final StudentRepository studentRepository;
	private final UniversityRepository universityRepository;
	private final MajorRepository majorRepository;
	private final InsertUserService insertUserService;

	// Creates the user (role USER) and its student profile together. If either fails, neither is saved.
	@Transactional
	public Student insert(StudentForm form) {
		University university = universityRepository.findById(form.getUniversityId())
				.orElseThrow(() -> new StudentFormException("universityId", "The selected university does not exist."));
		Major major = majorRepository.findById(form.getMajorId())
				.orElseThrow(() -> new StudentFormException("majorId", "The selected major does not exist."));

		String nationalId = form.getNationalId().strip();
		if (studentRepository.existsByNationalId(nationalId)) {
			throw duplicateNationalId();
		}

		// Rejects a duplicate email.
		User user = insertUserService.insert(toUserForm(form));

		Student student = new Student();
		student.setUser(user);
		student.setUniversity(university);
		student.setMajor(major);
		student.setUniversityStudentNumber(form.getUniversityStudentNumber().strip());
		student.setNationalId(nationalId);
		student.setPhone(StringUtils.hasText(form.getPhone()) ? form.getPhone().strip() : null);
		student.setGpa(form.getGpa());

		try {
			return studentRepository.save(student);
		}
		catch (DataIntegrityViolationException ex) {
			// Another request may have saved the same national ID after the check above. The failed
			// insert aborts this transaction, so the check cannot be repeated here.
			throw duplicateNationalId();
		}
	}

	private UserForm toUserForm(StudentForm form) {
		UserForm userForm = new UserForm();
		userForm.setFullName(form.getFullName());
		userForm.setEmail(form.getEmail());
		userForm.setPassword(form.getPassword());
		return userForm;
	}

	private StudentFormException duplicateNationalId() {
		return new StudentFormException("nationalId", "A student with this national ID already exists.");
	}

}
