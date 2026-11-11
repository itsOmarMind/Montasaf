package com.montasaf.Service.Department;

import com.montasaf.Dto.Department.DepartmentForm;
import com.montasaf.Entity.Department;
import com.montasaf.Repo.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InsertDepartmentService {

	private final DepartmentRepository departmentRepository;

	@Transactional
	public Department insert(DepartmentForm form) {
		Department department = new Department();
		department.setName(form.getName().strip());
		department.setDescription(StringUtils.hasText(form.getDescription()) ? form.getDescription().strip() : null);
		return departmentRepository.save(department);
	}

}
