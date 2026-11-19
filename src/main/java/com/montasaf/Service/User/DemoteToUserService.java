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
public class DemoteToUserService {

	private final UserRepository userRepository;

	/* Only the role and the department change. The opportunities they created and the applications they
	  reviewed stay on their account, so the history of who published or reviewed what is not lost. */
	@Transactional
	public User demote(Integer userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + userId));

		if (user.getRole() != UserRole.DEPARTMENT_ADMIN) {
			throw new RoleChangeNotAllowedException("Only department admins can be downgraded here.");
		}

		user.setRole(UserRole.USER);
		// A regular user administers no department.
		user.setDepartment(null);

		return userRepository.save(user);
	}

}
