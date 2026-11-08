package com.montasaf.service.university;

import com.montasaf.entity.University;
import com.montasaf.repo.UniversityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindAllUniversitiesService {

	private final UniversityRepository universityRepository;

	public List<University> findAll() {
		return universityRepository.findAll();
	}

}
