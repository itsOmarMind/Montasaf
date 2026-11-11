package com.montasaf.Repo;

import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

	@Override
	@EntityGraph(attributePaths = {"department"})
	List<User> findAll();

	@EntityGraph(attributePaths = {"department"})
	List<User> findByRoleIn(Collection<UserRole> roles);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByRole(UserRole role);

}
