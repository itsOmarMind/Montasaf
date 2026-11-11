package com.montasaf.Repo;

import com.montasaf.Entity.University;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversityRepository extends JpaRepository<University, Integer> {

	boolean existsByName(String name);

}
