package com.montasaf.Repo;

import com.montasaf.Entity.Application;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {

    /* Loads each application together with its student (and their user), university, opportunity, major and reviewer
      in one query. Without it, the list page would run many extra queries and could throw LazyInitializationException. */
    @Override
	@EntityGraph(attributePaths = {"student", "student.user", "student.university", "opportunityMajor", "opportunityMajor.opportunity",
			"opportunityMajor.major", "reviewedBy"})
	List<Application> findAll();

	boolean existsByStudent_StudentIdAndOpportunityMajor_OpportunityMajorId(Integer studentId, Integer opportunityMajorId);

}
