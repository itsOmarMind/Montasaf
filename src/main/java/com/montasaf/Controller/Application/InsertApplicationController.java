package com.montasaf.Controller.Application;

import com.montasaf.Dto.Application.ApplicationForm;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Application.InsertApplicationService;
import com.montasaf.Service.OpportunityMajor.FindAllOpportunityMajorsService;
import com.montasaf.Service.User.FindStudentsService;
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
@RequestMapping("/applications")
@RequiredArgsConstructor
public class InsertApplicationController {

	private final InsertApplicationService insertApplicationService;
	private final FindStudentsService findStudentsService;
	private final FindAllOpportunityMajorsService findAllOpportunityMajorsService;

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("applicationForm", new ApplicationForm());
		addDropdownOptions(model);
		return "applications/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("applicationForm") ApplicationForm applicationForm,
			BindingResult bindingResult, Model model) {
		if (!bindingResult.hasErrors()) {
			try {
				insertApplicationService.insert(applicationForm);
				return "redirect:/applications";
			}
			catch (StudentFormException ex) {
				if (ex.getField() == null) {
					bindingResult.reject("application.notSaved", ex.getMessage());
				}
				else {
					bindingResult.rejectValue(ex.getField(), "application.invalid", ex.getMessage());
				}
			}
		}
		addDropdownOptions(model);
		return "applications/form";
	}

	// TODO: Replace the student dropdown with the logged-in user.
	private void addDropdownOptions(Model model) {
		model.addAttribute("students", findStudentsService.findAll());
		model.addAttribute("opportunityMajors", findAllOpportunityMajorsService.findAll());
	}

}
