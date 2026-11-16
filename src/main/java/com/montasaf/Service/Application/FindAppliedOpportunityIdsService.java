package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Repo.ApplicationRepository;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAppliedOpportunityIdsService {

	private final ApplicationRepository applicationRepository;

	/* The opportunities one user has already applied to. The opportunities page uses it to show
	  "Applied" instead of the Apply button. Empty for visitors who are not logged in. */
	@Transactional(readOnly = true)
	public Set<Integer> findByUserEmail(String email) {
		if (email == null) {
			return Set.of();
		}
		return applicationRepository.findByUser_EmailIgnoreCase(email).stream()
				.map(Application::getOpportunityMajor)
				.map(opportunityMajor -> opportunityMajor.getOpportunity().getOpportunityId())
				.collect(Collectors.toUnmodifiableSet());
	}

}
