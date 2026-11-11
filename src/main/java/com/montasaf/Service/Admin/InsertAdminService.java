package com.montasaf.Service.Admin;

import com.montasaf.Dto.Admin.AdminForm;
import com.montasaf.Entity.Admin;
import com.montasaf.Entity.Department;
import com.montasaf.Enums.AdminRole;
import com.montasaf.Repo.AdminRepository;
import com.montasaf.Repo.DepartmentRepository;
import com.montasaf.Service.StudentFormException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsertAdminService {

	private final AdminRepository adminRepository;
	private final DepartmentRepository departmentRepository;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Transactional
	public Admin insert(AdminForm form) {
		Department department = findDepartment(form);

		String email = form.getEmail().strip();
		if (adminRepository.existsByEmail(email)) {
			throw duplicateEmail();
		}

		Admin admin = new Admin();
		admin.setDepartment(department);
		admin.setFullName(form.getFullName().strip());
		admin.setEmail(email);
		admin.setPasswordHash(passwordEncoder.encode(form.getPassword()));
		admin.setRole(form.getRole());

		try {
			return adminRepository.save(admin);
		}
		catch (DataIntegrityViolationException ex) {
			// Another request may have saved the same email after the check above. The failed
			// insert aborts this transaction, so the check cannot be repeated here.
			throw duplicateEmail();
		}
	}

	private Department findDepartment(AdminForm form) {
		if (form.getRole() == AdminRole.SUPER_ADMIN) {
			return null;
		}
		if (form.getDepartmentId() == null) {
			throw new StudentFormException("departmentId", "Please select a department.");
		}
		return departmentRepository.findById(form.getDepartmentId())
				.orElseThrow(() -> new StudentFormException("departmentId", "The selected department does not exist."));
	}

	private StudentFormException duplicateEmail() {
		return new StudentFormException("email", "An admin with this email already exists.");
	}

}
