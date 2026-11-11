package com.montasaf.Controller.Student;

import com.montasaf.Service.Student.FindAllStudentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/students")
@RequiredArgsConstructor
public class FindAllStudentsController {

	private final FindAllStudentsService findAllStudentsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("students", findAllStudentsService.findAll());
		return "students/list";
	}

}
