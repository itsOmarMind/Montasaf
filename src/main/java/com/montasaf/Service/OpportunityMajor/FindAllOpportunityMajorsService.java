package com.montasaf.Service.OpportunityMajor;

import com.montasaf.Entity.OpportunityMajor;
import com.montasaf.Repo.OpportunityMajorRepository;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAllOpportunityMajorsService {

	// Groups the rows by opportunity, then lists each opportunity's majors by name.
	private static final Comparator<OpportunityMajor> BY_OPPORTUNITY = Comparator
			.comparing((OpportunityMajor opportunityMajor) -> opportunityMajor.getOpportunity().getTitle(),
					String.CASE_INSENSITIVE_ORDER)
			.thenComparing(opportunityMajor -> opportunityMajor.getOpportunity().getOpportunityId())
			.thenComparing(opportunityMajor -> opportunityMajor.getMajor().getName(), String.CASE_INSENSITIVE_ORDER);

	private final OpportunityMajorRepository opportunityMajorRepository;

	@Transactional(readOnly = true)
	public List<OpportunityMajor> findAll() {
		return opportunityMajorRepository.findAll().stream().sorted(BY_OPPORTUNITY).toList();
	}

}
