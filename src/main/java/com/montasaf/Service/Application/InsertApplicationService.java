package com.montasaf.Service.Application;

import com.montasaf.Dto.Application.ApplicationForm;
import com.montasaf.Entity.Application;
import com.montasaf.Entity.Opportunity;
import com.montasaf.Entity.OpportunityMajor;
import com.montasaf.Entity.User;
import com.montasaf.Enums.ApplicationStatus;
import com.montasaf.Enums.OpportunityStatus;
import com.montasaf.Repo.ApplicationRepository;
import com.montasaf.Repo.OpportunityMajorRepository;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsertApplicationService {

	private final ApplicationRepository applicationRepository;
	private final UserRepository userRepository;
	private final OpportunityMajorRepository opportunityMajorRepository;

	@Transactional
	public Application insert(ApplicationForm form) {
		User user = userRepository.findById(form.getUserId())
				.orElseThrow(() -> new StudentFormException("userId", "The selected student does not exist."));
		OpportunityMajor opportunityMajor = opportunityMajorRepository.findById(form.getOpportunityMajorId())
				.orElseThrow(() -> new StudentFormException("opportunityMajorId",
						"The selected opportunity major does not exist."));

		// Accounts created before student details were required have no major.
		if (user.getMajor() == null) {
			throw new StudentFormException("userId", "This account has no major, so it cannot apply.");
		}

		Opportunity opportunity = opportunityMajor.getOpportunity();
		if (opportunity.getStatus() != OpportunityStatus.OPEN) {
			throw new StudentFormException("opportunityMajorId", "This opportunity is not open for applications.");
		}
		if (LocalDate.now().isAfter(opportunity.getApplicationDeadline())) {
			throw new StudentFormException("opportunityMajorId", "The application deadline for this opportunity has passed.");
		}
		if (!user.getMajor().getMajorId().equals(opportunityMajor.getMajor().getMajorId())) {
			throw new StudentFormException("opportunityMajorId", "This seat is for a different major than the student's major.");
		}
		if (applicationRepository.existsByUser_UserIdAndOpportunityMajor_OpportunityMajorId(
				user.getUserId(), opportunityMajor.getOpportunityMajorId())) {
			throw duplicateApplication();
		}

		Application application = new Application();
		application.setUser(user);
		application.setOpportunityMajor(opportunityMajor);
		application.setStatus(ApplicationStatus.PENDING);
		application.setReviewedBy(null);
		application.setReviewedAt(null);
		application.setAdminNotes(null);

		try {
			return applicationRepository.save(application);
		}
		catch (DataIntegrityViolationException ex) {
			/* Another request may have saved the same application after the check above. The failed
			  insert aborts this transaction, so the check cannot be repeated here.*/
			throw duplicateApplication();
		}
	}

	private StudentFormException duplicateApplication() {
		return new StudentFormException("opportunityMajorId", "This student has already applied for this opportunity major.");
	}

}
