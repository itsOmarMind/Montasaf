package com.montasaf.Service.Major;

import com.montasaf.Dto.Major.MajorForm;
import com.montasaf.Entity.Major;
import com.montasaf.Repo.MajorRepository;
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
