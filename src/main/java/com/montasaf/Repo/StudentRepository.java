package com.montasaf.Repo;

import com.montasaf.Entity.Student;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Integer> {

	@Override
	@EntityGraph(attributePaths = {"university", "major"})
	List<Student> findAll();

	boolean existsByNationalId(String nationalId);

	boolean existsByEmail(String email);

}
