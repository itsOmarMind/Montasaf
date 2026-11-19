package com.montasaf.Repo;

import com.montasaf.Entity.Application;
import com.montasaf.Enums.ApplicationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {

    /* Loads each application together with its user, university, opportunity, department, major and
      reviewer in one query. Without it, the list page would run many extra queries and could throw
      LazyInitializationException. */
    @Override
	@EntityGraph(attributePaths = {"user", "user.university", "opportunityMajor", "opportunityMajor.opportunity",
			"opportunityMajor.opportunity.department", "opportunityMajor.major", "reviewedBy"})
	List<Application> findAll();

	// The same list narrowed to one department, for a department admin.
	@EntityGraph(attributePaths = {"user", "user.university", "opportunityMajor", "opportunityMajor.opportunity",
			"opportunityMajor.opportunity.department", "opportunityMajor.major", "reviewedBy"})
	List<Application> findByOpportunityMajor_Opportunity_Department_DepartmentId(Integer departmentId);

	// One user's own applications, for the "My applications" page.
	@EntityGraph(attributePaths = {"opportunityMajor", "opportunityMajor.opportunity",
			"opportunityMajor.opportunity.department", "opportunityMajor.major", "reviewedBy"})
	List<Application> findByUser_EmailIgnoreCase(String email);

	boolean existsByUser_UserIdAndOpportunityMajor_OpportunityMajorId(Integer userId, Integer opportunityMajorId);

	// The seat check when accepting: how many seats of this major are already given away.
	int countByOpportunityMajor_OpportunityMajorIdAndStatus(Integer opportunityMajorId, ApplicationStatus status);

	/* The same counts for every major at once, so the list page can show the filled seats on each card
	  without a query per card. Majors with no accepted application are simply absent. */
	@Query("SELECT a.opportunityMajor.opportunityMajorId, COUNT(a) FROM Application a "
			+ "WHERE a.status = com.montasaf.Enums.ApplicationStatus.ACCEPTED "
			+ "GROUP BY a.opportunityMajor.opportunityMajorId")
	List<Object[]> countAcceptedByOpportunityMajor();

}
