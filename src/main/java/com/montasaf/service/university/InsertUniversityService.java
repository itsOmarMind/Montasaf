package com.montasaf.service.university;

import com.montasaf.dto.UniversityForm;
import com.montasaf.entity.University;
import com.montasaf.repo.UniversityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InsertUniversityService {

	private final UniversityRepository universityRepository;

	public University insert(UniversityForm form) {
		University university = new University();
		university.setName(form.getName().strip());
		university.setCity(StringUtils.hasText(form.getCity()) ? form.getCity().strip() : null);
		return universityRepository.save(university);
	}

}
