package com.montasaf.Controller.University;

import com.montasaf.Dto.University.UniversityForm;
import com.montasaf.Service.University.InsertUniversityService;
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
public class InsertUniversityController {

	private final InsertUniversityService insertUniversityService;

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
