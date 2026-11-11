package com.montasaf.Controller.Student;

import com.montasaf.Dto.Student.StudentForm;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Major.FindAllMajorsService;
import com.montasaf.Service.Student.InsertStudentService;
import com.montasaf.Service.University.FindAllUniversitiesService;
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
public class InsertStudentController {

	private final InsertStudentService insertStudentService;
	private final FindAllUniversitiesService findAllUniversitiesService;
	private final FindAllMajorsService findAllMajorsService;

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
