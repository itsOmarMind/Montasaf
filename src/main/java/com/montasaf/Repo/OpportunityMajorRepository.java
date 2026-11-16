package com.montasaf.Repo;

import com.montasaf.Entity.OpportunityMajor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityMajorRepository extends JpaRepository<OpportunityMajor, Integer> {

	@Override
	@EntityGraph(attributePaths = {"opportunity", "major"})
	List<OpportunityMajor> findAll();

	// The seat a user applies for: the row joining their own major to the opportunity.
	Optional<OpportunityMajor> findByOpportunity_OpportunityIdAndMajor_MajorId(Integer opportunityId, Integer majorId);

	boolean existsByOpportunity_OpportunityIdAndMajor_MajorId(Integer opportunityId, Integer majorId);

}
