package com.montasaf.Service.Department;

import com.montasaf.Entity.Department;
import com.montasaf.Repo.DepartmentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAllDepartmentsService {

	private final DepartmentRepository departmentRepository;

	@Transactional(readOnly = true)
	public List<Department> findAll() {
		return departmentRepository.findAll();
	}

}
