package com.montasaf.Service.User;

import com.montasaf.Dto.User.UserUpdateForm;
import com.montasaf.Entity.Major;
import com.montasaf.Entity.University;
import com.montasaf.Entity.User;
import com.montasaf.Exception.EmailAlreadyInUseException;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.UniversityRepository;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UpdateUserByIdService {

	private final UserRepository userRepository;
	private final UniversityRepository universityRepository;
	private final MajorRepository majorRepository;

	// Fills the edit form with what is stored today. The password, role and department are left out on purpose.
	@Transactional(readOnly = true)
	public UserUpdateForm getUserByIdForUpdate(Integer id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));

		UserUpdateForm form = new UserUpdateForm();
		form.setFullName(user.getFullName());
		form.setEmail(user.getEmail());
		form.setUniversityId(user.getUniversity() != null ? user.getUniversity().getUniversityId() : null);
		form.setMajorId(user.getMajor() != null ? user.getMajor().getMajorId() : null);
		form.setUniversityStudentNumber(user.getUniversityStudentNumber());
		form.setNationalId(user.getNationalId());
		form.setPhone(user.getPhone());
		form.setGpa(user.getGpa());
		return form;
	}

	@Transactional
	public User updateUser(Integer id, UserUpdateForm form) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));

		// Emails are stored in lowercase because login looks them up in lowercase.
		String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
		if (userRepository.existsByEmailIgnoreCaseAndUserIdNot(email, id)) {
			throw new EmailAlreadyInUseException("Email is already in use!");
		}

		University university = universityRepository.findById(form.getUniversityId())
				.orElseThrow(() -> new StudentFormException("universityId", "The selected university does not exist."));
		Major major = majorRepository.findById(form.getMajorId())
				.orElseThrow(() -> new StudentFormException("majorId", "The selected major does not exist."));

		String nationalId = form.getNationalId().strip();
		if (userRepository.existsByNationalIdAndUserIdNot(nationalId, id)) {
			throw new StudentFormException("nationalId", "A user with this national ID already exists.");
		}

		user.setFullName(form.getFullName().strip());
		user.setEmail(email);
		user.setUniversity(university);
		user.setMajor(major);
		user.setUniversityStudentNumber(form.getUniversityStudentNumber().strip());
		user.setNationalId(nationalId);
		user.setPhone(StringUtils.hasText(form.getPhone()) ? form.getPhone().strip() : null);
		user.setGpa(form.getGpa());

		return userRepository.save(user);
	}

}
