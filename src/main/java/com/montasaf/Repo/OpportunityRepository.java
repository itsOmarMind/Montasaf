package com.montasaf.Repo;

import com.montasaf.Entity.Opportunity;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityRepository extends JpaRepository<Opportunity, Integer> {

	@Override
	@EntityGraph(attributePaths = {"department", "createdBy"})
	List<Opportunity> findAll();

}
