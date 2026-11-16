package com.montasaf.Repo;

import com.montasaf.Entity.Application;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {

    /* Loads each application together with its user, university, opportunity, major and reviewer
      in one query. Without it, the list page would run many extra queries and could throw LazyInitializationException. */
    @Override
	@EntityGraph(attributePaths = {"user", "user.university", "opportunityMajor", "opportunityMajor.opportunity",
			"opportunityMajor.major", "reviewedBy"})
	List<Application> findAll();

	// One user's own applications, for the "My applications" page.
	@EntityGraph(attributePaths = {"opportunityMajor", "opportunityMajor.opportunity",
			"opportunityMajor.opportunity.department", "opportunityMajor.major"})
	List<Application> findByUser_EmailIgnoreCase(String email);

	boolean existsByUser_UserIdAndOpportunityMajor_OpportunityMajorId(Integer userId, Integer opportunityMajorId);

}
