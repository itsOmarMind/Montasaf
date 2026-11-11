package com.montasaf.Controller.Department;

import com.montasaf.Service.Department.FindAllDepartmentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/departments")
@RequiredArgsConstructor
public class FindAllDepartmentsController {

	private final FindAllDepartmentsService findAllDepartmentsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("departments", findAllDepartmentsService.findAll());
		return "departments/list";
	}

}
