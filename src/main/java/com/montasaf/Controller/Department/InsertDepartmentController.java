package com.montasaf.Controller.Department;

import com.montasaf.Dto.Department.DepartmentForm;
import com.montasaf.Service.Department.InsertDepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/departments")
@RequiredArgsConstructor
public class InsertDepartmentController {

	private final InsertDepartmentService insertDepartmentService;

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("departmentForm", new DepartmentForm());
		return "departments/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("departmentForm") DepartmentForm departmentForm, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "departments/form";
		}
		insertDepartmentService.insert(departmentForm);
		return "redirect:/departments";
	}

}
