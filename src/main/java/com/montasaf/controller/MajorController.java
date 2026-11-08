package com.montasaf.controller;

import com.montasaf.dto.MajorForm;
import com.montasaf.service.major.FindAllMajorsService;
import com.montasaf.service.major.InsertMajorService;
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
@RequestMapping("/majors")
@RequiredArgsConstructor
public class MajorController {

	private final InsertMajorService insertMajorService;
	private final FindAllMajorsService findAllMajorsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("majors", findAllMajorsService.findAll());
		return "majors/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("majorForm", new MajorForm());
		return "majors/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("majorForm") MajorForm majorForm, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "majors/form";
		}
		insertMajorService.insert(majorForm);
		return "redirect:/majors";
	}

}
