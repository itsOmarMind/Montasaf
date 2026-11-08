package com.montasaf.controller;

import com.montasaf.dto.UniversityForm;
import com.montasaf.service.university.FindAllUniversitiesService;
import com.montasaf.service.university.InsertUniversityService;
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
@RequestMapping("/universities")
@RequiredArgsConstructor
public class UniversityController {

	private final InsertUniversityService insertUniversityService;
	private final FindAllUniversitiesService findAllUniversitiesService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("universities", findAllUniversitiesService.findAll());
		return "universities/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("universityForm", new UniversityForm());
		return "universities/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("universityForm") UniversityForm universityForm, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "universities/form";
		}
		insertUniversityService.insert(universityForm);
		return "redirect:/universities";
	}

}
