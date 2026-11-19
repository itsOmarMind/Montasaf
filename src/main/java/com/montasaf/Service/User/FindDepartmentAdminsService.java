package com.montasaf.Service.User;

import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindDepartmentAdminsService {

	private final UserRepository userRepository;

	// The exact role, not the hierarchy: super admins are managed elsewhere, not listed here.
	@Transactional(readOnly = true)
	public List<User> findAll() {
		return userRepository.findByRoleOrderByFullNameAsc(UserRole.DEPARTMENT_ADMIN);
	}

}
