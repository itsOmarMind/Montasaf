package com.montasaf.service.major;

import com.montasaf.dto.MajorForm;
import com.montasaf.entity.Major;
import com.montasaf.repo.MajorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InsertMajorService {

	private final MajorRepository majorRepository;

	public Major insert(MajorForm form) {
		Major major = new Major();
		major.setName(form.getName().strip());
		return majorRepository.save(major);
	}

}
