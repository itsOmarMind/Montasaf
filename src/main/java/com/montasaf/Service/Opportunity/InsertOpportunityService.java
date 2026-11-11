package com.montasaf.Service.Opportunity;

import com.montasaf.Dto.Opportunity.OpportunityForm;
import com.montasaf.Entity.Admin;
import com.montasaf.Entity.Department;
import com.montasaf.Entity.Opportunity;
import com.montasaf.Enums.AdminRole;
import com.montasaf.Enums.OpportunityStatus;
import com.montasaf.Repo.AdminRepository;
import com.montasaf.Repo.DepartmentRepository;
import com.montasaf.Repo.OpportunityRepository;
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
	private final AdminRepository adminRepository;

	@Transactional
	public Opportunity insert(OpportunityForm form, Integer createdByAdminId) {
		Department department = departmentRepository.findById(form.getDepartmentId())
				.orElseThrow(() -> new StudentFormException("departmentId", "The selected department does not exist."));

		// The admin ID is not a form field, so this is reported as a form-wide error.
		Admin createdBy = Optional.ofNullable(createdByAdminId).flatMap(adminRepository::findById)
				.orElseThrow(() -> new StudentFormException(null, "The admin creating this opportunity does not exist."));

		if (form.getApplicationDeadline().isAfter(form.getStartDate())) {
			throw new StudentFormException("applicationDeadline", "The application deadline cannot be after the start date.");
		}
		if (createdBy.getRole() == AdminRole.DEPARTMENT_ADMIN && !belongsToDepartment(createdBy, department)) {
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

	private boolean belongsToDepartment(Admin admin, Department department) {
		return admin.getDepartment() != null
				&& admin.getDepartment().getDepartmentId().equals(department.getDepartmentId());
	}

}
