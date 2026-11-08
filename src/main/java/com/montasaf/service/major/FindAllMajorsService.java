package com.montasaf.service.major;

import com.montasaf.entity.Major;
import com.montasaf.repo.MajorRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindAllMajorsService {

	private final MajorRepository majorRepository;

	public List<Major> findAll() {
		return majorRepository.findAll();
	}

}
