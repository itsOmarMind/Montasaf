package com.montasaf.service.student;

import com.montasaf.Entity.Student;
import com.montasaf.repo.StudentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindAllStudentsService {

	private final StudentRepository studentRepository;

	public List<Student> findAll() {
		return studentRepository.findAll();
	}

}
