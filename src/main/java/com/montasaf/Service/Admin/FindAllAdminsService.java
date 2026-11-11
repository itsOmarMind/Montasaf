package com.montasaf.Service.Admin;

import com.montasaf.Entity.Admin;
import com.montasaf.Repo.AdminRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindAllAdminsService {

	private final AdminRepository adminRepository;

	@Transactional(readOnly = true)
	public List<Admin> findAll() {
		return adminRepository.findAll();
	}

}
