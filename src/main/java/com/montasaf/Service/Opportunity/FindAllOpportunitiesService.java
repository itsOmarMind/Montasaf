package com.montasaf.Service.Opportunity;

import com.montasaf.Entity.Opportunity;
import com.montasaf.Repo.OpportunityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAllOpportunitiesService {

	private final OpportunityRepository opportunityRepository;

	@Transactional(readOnly = true)
	public List<Opportunity> findAll() {
		return opportunityRepository.findAll();
	}

}
