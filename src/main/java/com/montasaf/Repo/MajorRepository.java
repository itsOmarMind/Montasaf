package com.montasaf.Repo;

import com.montasaf.Entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MajorRepository extends JpaRepository<Major, Integer> {

	boolean existsByName(String name);

}
