package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Entity.User;
import com.montasaf.Enums.ApplicationStatus;
import com.montasaf.Enums.UserRole;
import com.montasaf.Exception.ReviewNotAllowedException;
import com.montasaf.Repo.ApplicationRepository;
import com.montasaf.Repo.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/* The checks accepting and rejecting both need. Accepting adds the seat check of its own, so the two
  services stay one per operation and share only what is identical between them. */
@Component
@RequiredArgsConstructor
class ReviewApplicationGuard {

	// A note longer than this would not fit the card, and it is the student who has to read it.
	static final int MAX_NOTES_LENGTH = 500;

	static final String WRONG_DEPARTMENT = "You can only review applications for your own department.";

	private final ApplicationRepository applicationRepository;
	private final UserRepository userRepository;

	Application loadApplication(Integer applicationId) {
		return applicationRepository.findById(applicationId)
				.orElseThrow(() -> new IllegalArgumentException("No application exists with id " + applicationId + "."));
	}

	// The reviewer comes from the login, never from the request, so nobody can review as someone else.
	User loadReviewer(String reviewerEmail) {
		return userRepository.findByEmailIgnoreCase(reviewerEmail)
				.orElseThrow(() -> new IllegalArgumentException("No account exists for " + reviewerEmail + "."));
	}

	/* Hiding the buttons is not enough: a POST sent by hand reaches the service directly, so the
	  department and the status are checked here. */
	void checkReviewAllowed(Application application, User reviewer) {
		if (reviewer.getRole() != UserRole.SUPER_ADMIN) {
			// An admin without a department owns no applications at all, so there is nothing to review.
			if (reviewer.getDepartment() == null) {
				throw new ReviewNotAllowedException(WRONG_DEPARTMENT);
			}

			Integer applicationDepartmentId = application.getOpportunityMajor().getOpportunity()
					.getDepartment().getDepartmentId();
			if (!reviewer.getDepartment().getDepartmentId().equals(applicationDepartmentId)) {
				throw new ReviewNotAllowedException(WRONG_DEPARTMENT);
			}
		}

		if (application.getStatus() != ApplicationStatus.PENDING) {
			throw new ReviewNotAllowedException("This application has already been reviewed.");
		}
	}

	// Blank stays as an empty note rather than null, so the card has nothing to show instead of "null".
	String normalizeNotes(String adminNotes) {
		String notes = adminNotes == null ? "" : adminNotes.strip();

		if (notes.length() > MAX_NOTES_LENGTH) {
			throw new ReviewNotAllowedException(
					"The note to the student cannot be longer than " + MAX_NOTES_LENGTH + " characters.");
		}

		return notes;
	}

	Application applyReview(Application application, User reviewer, ApplicationStatus status, String notes) {
		application.setStatus(status);
		application.setReviewedBy(reviewer);
		application.setReviewedAt(LocalDateTime.now());
		application.setAdminNotes(notes);

		return applicationRepository.save(application);
	}

}
