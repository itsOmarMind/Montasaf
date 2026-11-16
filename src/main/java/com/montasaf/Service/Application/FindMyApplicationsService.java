package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Repo.ApplicationRepository;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindMyApplicationsService {

	// Newest first. The ID breaks ties between applications saved at the same moment.
	private static final Comparator<Application> NEWEST_FIRST = Comparator
			.comparing(Application::getAppliedAt)
			.thenComparing(Application::getApplicationId)
			.reversed();

	private final ApplicationRepository applicationRepository;

	@Transactional(readOnly = true)
	public List<Application> findByUserEmail(String email) {
		return applicationRepository.findByUser_EmailIgnoreCase(email).stream().sorted(NEWEST_FIRST).toList();
	}

}
