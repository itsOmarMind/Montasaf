package com.montasaf.Repo;

import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

	@Override
	@EntityGraph(attributePaths = {"department", "university", "major"})
	List<User> findAll();

	@EntityGraph(attributePaths = {"department", "university", "major"})
	List<User> findByRoleIn(Collection<UserRole> roles);

	// Only the department is loaded: the department admins page shows nothing else from the account.
	@EntityGraph(attributePaths = {"department"})
	List<User> findByRoleOrderByFullNameAsc(UserRole role);

	Optional<User> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByNationalId(String nationalId);

	// The "AndUserIdNot" variants skip the user being edited, so saving a profile unchanged is not a duplicate.
	boolean existsByEmailIgnoreCaseAndUserIdNot(String email, Integer userId);

	boolean existsByNationalIdAndUserIdNot(String nationalId, Integer userId);

}
