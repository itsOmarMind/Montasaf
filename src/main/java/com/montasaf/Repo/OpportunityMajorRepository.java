package com.montasaf.Repo;

import com.montasaf.Entity.OpportunityMajor;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityMajorRepository extends JpaRepository<OpportunityMajor, Integer> {

	@Override
	@EntityGraph(attributePaths = {"opportunity", "major"})
	List<OpportunityMajor> findAll();

	boolean existsByOpportunity_OpportunityIdAndMajor_MajorId(Integer opportunityId, Integer majorId);

}
