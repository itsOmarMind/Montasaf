package com.montasaf.Service.User;

import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Exception.RoleChangeNotAllowedException;
import com.montasaf.Repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PromoteToSuperAdminService {

	private final UserRepository userRepository;

	// Only a department admin can be promoted here, so this page cannot turn a student into an admin.
	@Transactional
	public User promote(Integer userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + userId));

		if (user.getRole() != UserRole.DEPARTMENT_ADMIN) {
			throw new RoleChangeNotAllowedException("Only department admins can be promoted here.");
		}

		user.setRole(UserRole.SUPER_ADMIN);
		// A super admin oversees the whole platform, so they belong to no single department.
		user.setDepartment(null);

		return userRepository.save(user);
	}

}
