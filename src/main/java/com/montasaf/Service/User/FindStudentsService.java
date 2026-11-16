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
public class FindStudentsService {

	private final UserRepository userRepository;

	// Students are the accounts with the USER role.
	@Transactional(readOnly = true)
	public List<User> findAll() {
		return userRepository.findByRoleIn(List.of(UserRole.USER));
	}

}
