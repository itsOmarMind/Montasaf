package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Entity.User;
import com.montasaf.Enums.ApplicationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RejectApplicationService {

	private final ReviewApplicationGuard reviewApplicationGuard;

	// Rejecting frees no seat and fills none, so there is nothing to count here.
	@Transactional
	public Application reject(Integer applicationId, String reviewerEmail, String adminNotes) {
		Application application = reviewApplicationGuard.loadApplication(applicationId);
		User reviewer = reviewApplicationGuard.loadReviewer(reviewerEmail);

		reviewApplicationGuard.checkReviewAllowed(application, reviewer);
		String notes = reviewApplicationGuard.normalizeNotes(adminNotes);

		return reviewApplicationGuard.applyReview(application, reviewer, ApplicationStatus.REJECTED, notes);
	}

}
