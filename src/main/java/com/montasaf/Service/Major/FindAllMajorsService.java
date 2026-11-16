package com.montasaf.Service.Major;

import com.montasaf.Entity.Major;
import com.montasaf.Repo.MajorRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindAllMajorsService {

	private final MajorRepository majorRepository;

	public List<Major> findAll() {
		return majorRepository.findAll(Sort.by("name"));
	}

}
