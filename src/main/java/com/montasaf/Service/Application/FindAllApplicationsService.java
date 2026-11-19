package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.ApplicationRepository;
import com.montasaf.Repo.UserRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAllApplicationsService {

	// Newest first. The ID breaks ties between applications saved at the same moment.
	private static final Comparator<Application> NEWEST_FIRST = Comparator
			.comparing(Application::getAppliedAt)
			.thenComparing(Application::getApplicationId)
			.reversed();

	private final ApplicationRepository applicationRepository;
	private final UserRepository userRepository;

	/* A super admin oversees the whole platform and sees every application; a department admin sees
	  only the applications they are allowed to review, which is their own department's. */
	@Transactional(readOnly = true)
	public List<Application> findVisibleTo(String viewerEmail) {
		User viewer = userRepository.findByEmailIgnoreCase(viewerEmail).orElse(null);
		if (viewer == null) {
			return List.of();
		}

		List<Application> applications;
		if (viewer.getRole() == UserRole.SUPER_ADMIN) {
			applications = applicationRepository.findAll();
		}
		else if (viewer.getDepartment() == null) {
			// An admin without a department owns no applications.
			applications = List.of();
		}
		else {
			applications = applicationRepository.findByOpportunityMajor_Opportunity_Department_DepartmentId(
					viewer.getDepartment().getDepartmentId());
		}

		return applications.stream().sorted(NEWEST_FIRST).toList();
	}

	// Accepted applications per opportunity major, keyed by opportunity_major_id, in one query.
	@Transactional(readOnly = true)
	public Map<Integer, Long> findAcceptedCounts() {
		Map<Integer, Long> counts = new HashMap<>();
		for (Object[] row : applicationRepository.countAcceptedByOpportunityMajor()) {
			counts.put((Integer) row[0], (Long) row[1]);
		}
		return counts;
	}

}
