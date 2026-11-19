package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Entity.OpportunityMajor;
import com.montasaf.Entity.User;
import com.montasaf.Enums.ApplicationStatus;
import com.montasaf.Exception.ReviewNotAllowedException;
import com.montasaf.Repo.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AcceptApplicationService {

	private final ApplicationRepository applicationRepository;
	private final ReviewApplicationGuard reviewApplicationGuard;

	@Transactional
	public Application accept(Integer applicationId, String reviewerEmail, String adminNotes) {
		Application application = reviewApplicationGuard.loadApplication(applicationId);
		User reviewer = reviewApplicationGuard.loadReviewer(reviewerEmail);

		reviewApplicationGuard.checkReviewAllowed(application, reviewer);
		String notes = reviewApplicationGuard.normalizeNotes(adminNotes);

		/* A seat can only be given away once, so the accepted applications for this major are counted
		  against the seats it offers. */
		OpportunityMajor opportunityMajor = application.getOpportunityMajor();
		int accepted = applicationRepository.countByOpportunityMajor_OpportunityMajorIdAndStatus(
				opportunityMajor.getOpportunityMajorId(), ApplicationStatus.ACCEPTED);

		if (accepted >= opportunityMajor.getSeatsCount()) {
			throw new ReviewNotAllowedException("All seats for this major are already filled.");
		}

		return reviewApplicationGuard.applyReview(application, reviewer, ApplicationStatus.ACCEPTED, notes);
	}

}
