package com.montasaf.Service.Application;

import com.montasaf.Entity.Application;
import com.montasaf.Entity.Opportunity;
import com.montasaf.Entity.OpportunityMajor;
import com.montasaf.Entity.User;
import com.montasaf.Enums.ApplicationStatus;
import com.montasaf.Enums.OpportunityStatus;
import com.montasaf.Enums.UserRole;
import com.montasaf.Exception.ApplicationNotAllowedException;
import com.montasaf.Repo.ApplicationRepository;
import com.montasaf.Repo.OpportunityMajorRepository;
import com.montasaf.Repo.OpportunityRepository;
import com.montasaf.Repo.UserRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApplyForOpportunityService {

	private final ApplicationRepository applicationRepository;
	private final OpportunityRepository opportunityRepository;
	private final OpportunityMajorRepository opportunityMajorRepository;
	private final UserRepository userRepository;

	// The user comes from the login, never from the request, so nobody can apply on someone else's behalf.
	@Transactional
	public Application apply(Integer opportunityId, String userEmail) {
		User user = userRepository.findByEmailIgnoreCase(userEmail)
				.orElseThrow(() -> new IllegalArgumentException("No account exists for " + userEmail + "."));

		/* Only students apply. The role hierarchy in SecurityConfig makes hasRole('USER') true for admins
		  as well, so the exact role is checked here. */
		if (user.getRole() != UserRole.USER) {
			throw new ApplicationNotAllowedException("Only students can apply for opportunities.");
		}

		Opportunity opportunity = opportunityRepository.findById(opportunityId)
				.orElseThrow(() -> new IllegalArgumentException("No opportunity exists with id " + opportunityId + "."));

		if (opportunity.getStatus() != OpportunityStatus.OPEN) {
			throw new ApplicationNotAllowedException("This opportunity is not open for applications.");
		}
		if (LocalDate.now().isAfter(opportunity.getApplicationDeadline())) {
			throw new ApplicationNotAllowedException("The application deadline has passed.");
		}

		// Accounts created before student details were required have no major.
		if (user.getMajor() == null) {
			throw new ApplicationNotAllowedException("Please complete your profile before applying.");
		}

		OpportunityMajor opportunityMajor = opportunityMajorRepository
				.findByOpportunity_OpportunityIdAndMajor_MajorId(opportunityId, user.getMajor().getMajorId())
				.orElseThrow(() -> new ApplicationNotAllowedException("This opportunity is not available for your major."));

		if (applicationRepository.existsByUser_UserIdAndOpportunityMajor_OpportunityMajorId(
				user.getUserId(), opportunityMajor.getOpportunityMajorId())) {
			throw new ApplicationNotAllowedException("You have already applied for this opportunity.");
		}

		Application application = new Application();
		application.setUser(user);
		application.setOpportunityMajor(opportunityMajor);
		application.setStatus(ApplicationStatus.PENDING);
		application.setReviewedBy(null);
		application.setReviewedAt(null);
		application.setAdminNotes(null);

		return applicationRepository.save(application);
	}

}
