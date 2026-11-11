package com.montasaf.Service.Opportunity;

import com.montasaf.Dto.Opportunity.OpportunityForm;
import com.montasaf.Entity.Department;
import com.montasaf.Entity.Opportunity;
import com.montasaf.Entity.User;
import com.montasaf.Enums.OpportunityStatus;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.DepartmentRepository;
import com.montasaf.Repo.OpportunityRepository;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InsertOpportunityService {

	private final OpportunityRepository opportunityRepository;
	private final DepartmentRepository departmentRepository;
	private final UserRepository userRepository;

	@Transactional
	public Opportunity insert(OpportunityForm form, Integer createdByAdminId) {
		Department department = departmentRepository.findById(form.getDepartmentId())
				.orElseThrow(() -> new StudentFormException("departmentId", "The selected department does not exist."));

		// The creator ID is not a form field, so these are reported as form-wide errors.
		User createdBy = Optional.ofNullable(createdByAdminId).flatMap(userRepository::findById)
				.orElseThrow(() -> new StudentFormException(null, "The user creating this opportunity does not exist."));
		if (createdBy.getRole() != UserRole.DEPARTMENT_ADMIN && createdBy.getRole() != UserRole.SUPER_ADMIN) {
			throw new StudentFormException(null, "Only department admins and super admins can create opportunities.");
		}

		if (form.getApplicationDeadline().isAfter(form.getStartDate())) {
			throw new StudentFormException("applicationDeadline", "The application deadline cannot be after the start date.");
		}
		if (createdBy.getRole() == UserRole.DEPARTMENT_ADMIN && !belongsToDepartment(createdBy, department)) {
			throw new StudentFormException("departmentId", "You can only create opportunities for your own department.");
		}

		Opportunity opportunity = new Opportunity();
		opportunity.setDepartment(department);
		opportunity.setCreatedBy(createdBy);
		opportunity.setTitle(form.getTitle().strip());
		opportunity.setDescription(form.getDescription().strip());
		opportunity.setRequirements(StringUtils.hasText(form.getRequirements()) ? form.getRequirements().strip() : null);
		opportunity.setLocation(form.getLocation().strip());
		opportunity.setDurationWeeks(form.getDurationWeeks());
		opportunity.setStartDate(form.getStartDate());
		opportunity.setApplicationDeadline(form.getApplicationDeadline());
		opportunity.setStatus(OpportunityStatus.DRAFT);
		return opportunityRepository.save(opportunity);
	}

	private boolean belongsToDepartment(User user, Department department) {
		return user.getDepartment() != null
				&& user.getDepartment().getDepartmentId().equals(department.getDepartmentId());
	}

}
