package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Repo.ApplicationRepository;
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

	// Every admin sees every department's applications, the same as a super admin does.
	@Transactional(readOnly = true)
	public List<Application> findAll() {
		return applicationRepository.findAll().stream().sorted(NEWEST_FIRST).toList();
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
