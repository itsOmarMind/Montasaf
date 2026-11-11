package com.montasaf.Service.OpportunityMajor;

import com.montasaf.Dto.OpportunityMajor.OpportunityMajorForm;
import com.montasaf.Entity.Major;
import com.montasaf.Entity.Opportunity;
import com.montasaf.Entity.OpportunityMajor;
import com.montasaf.Enums.OpportunityStatus;
import com.montasaf.Repo.MajorRepository;
import com.montasaf.Repo.OpportunityMajorRepository;
import com.montasaf.Repo.OpportunityRepository;
import com.montasaf.Service.StudentFormException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsertOpportunityMajorService {

	private final OpportunityMajorRepository opportunityMajorRepository;
	private final OpportunityRepository opportunityRepository;
	private final MajorRepository majorRepository;

	@Transactional
	public OpportunityMajor insert(OpportunityMajorForm form) {
		Opportunity opportunity = opportunityRepository.findById(form.getOpportunityId())
				.orElseThrow(() -> new StudentFormException("opportunityId", "The selected opportunity does not exist."));
		Major major = majorRepository.findById(form.getMajorId())
				.orElseThrow(() -> new StudentFormException("majorId", "The selected major does not exist."));

		if (opportunity.getStatus() != OpportunityStatus.DRAFT) {
			throw new StudentFormException("opportunityId", "Majors can only be added to draft opportunities.");
		}
		if (opportunityMajorRepository.existsByOpportunity_OpportunityIdAndMajor_MajorId(
				opportunity.getOpportunityId(), major.getMajorId())) {
			throw duplicateMajor();
		}

		OpportunityMajor opportunityMajor = new OpportunityMajor();
		opportunityMajor.setOpportunity(opportunity);
		opportunityMajor.setMajor(major);
		opportunityMajor.setSeatsCount(form.getSeatsCount());

		try {
			return opportunityMajorRepository.save(opportunityMajor);
		}
		catch (DataIntegrityViolationException ex) {
			// Another request may have added the same major after the check above. The failed
			// insert aborts this transaction, so the check cannot be repeated here.
			throw duplicateMajor();
		}
	}

	private StudentFormException duplicateMajor() {
		return new StudentFormException("majorId", "This major has already been added to the selected opportunity.");
	}

}
