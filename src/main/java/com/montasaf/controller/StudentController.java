package com.montasaf.controller;

import com.montasaf.dto.StudentForm;
import com.montasaf.service.StudentFormException;
import com.montasaf.service.major.FindAllMajorsService;
import com.montasaf.service.student.FindAllStudentsService;
import com.montasaf.service.student.InsertStudentService;
import com.montasaf.service.university.FindAllUniversitiesService;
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
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

	private final InsertStudentService insertStudentService;
	private final FindAllStudentsService findAllStudentsService;
	private final FindAllUniversitiesService findAllUniversitiesService;
	private final FindAllMajorsService findAllMajorsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("students", findAllStudentsService.findAll());
		return "students/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("studentForm", new StudentForm());
		addDropdownOptions(model);
		return "students/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("studentForm") StudentForm studentForm, BindingResult bindingResult,
			Model model) {
		if (!bindingResult.hasErrors()) {
			try {
				insertStudentService.insert(studentForm);
				return "redirect:/students";
			}
			catch (StudentFormException ex) {
				if (ex.getField() == null) {
					bindingResult.reject("student.notSaved", ex.getMessage());
				}
				else {
					bindingResult.rejectValue(ex.getField(), "student.invalid", ex.getMessage());
				}
			}
		}
		addDropdownOptions(model);
		return "students/form";
	}

	private void addDropdownOptions(Model model) {
		model.addAttribute("universities", findAllUniversitiesService.findAll());
		model.addAttribute("majors", findAllMajorsService.findAll());
	}

}
