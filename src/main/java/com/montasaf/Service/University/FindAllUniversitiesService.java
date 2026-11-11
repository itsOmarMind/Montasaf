package com.montasaf.Service.University;

import com.montasaf.Entity.University;
import com.montasaf.Repo.UniversityRepository;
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
