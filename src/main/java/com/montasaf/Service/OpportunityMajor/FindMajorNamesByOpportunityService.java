package com.montasaf.Service.OpportunityMajor;

import com.montasaf.Entity.OpportunityMajor;
import com.montasaf.Repo.OpportunityMajorRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindMajorNamesByOpportunityService {

	// Sorted before grouping, so the names under each opportunity come out alphabetically.
	private static final Comparator<OpportunityMajor> BY_MAJOR_NAME =
			Comparator.comparing(opportunityMajor -> opportunityMajor.getMajor().getName());

	private final OpportunityMajorRepository opportunityMajorRepository;

	/* The majors each opportunity is open to, keyed by opportunity ID, so the opportunities page can
	  show who qualifies without running one query per row. */
	@Transactional(readOnly = true)
	public Map<Integer, List<String>> findAll() {
		return opportunityMajorRepository.findAll().stream()
				.sorted(BY_MAJOR_NAME)
				.collect(Collectors.groupingBy(
						opportunityMajor -> opportunityMajor.getOpportunity().getOpportunityId(),
						Collectors.mapping(opportunityMajor -> opportunityMajor.getMajor().getName(),
								Collectors.toList())));
	}

}
