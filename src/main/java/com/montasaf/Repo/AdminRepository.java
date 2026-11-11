package com.montasaf.Repo;

import com.montasaf.Entity.Admin;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Integer> {

	@Override
	@EntityGraph(attributePaths = {"department"})
	List<Admin> findAll();

	boolean existsByEmail(String email);

}
