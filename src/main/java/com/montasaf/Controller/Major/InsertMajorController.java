package com.montasaf.Controller.Major;

import com.montasaf.Dto.Major.MajorForm;
import com.montasaf.Service.Major.InsertMajorService;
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
public class InsertMajorController {

	private final InsertMajorService insertMajorService;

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
