package com.montasaf.Controller.OpportunityMajor;

import com.montasaf.Dto.OpportunityMajor.OpportunityMajorForm;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Major.FindAllMajorsService;
import com.montasaf.Service.Opportunity.FindAllOpportunitiesService;
import com.montasaf.Service.OpportunityMajor.InsertOpportunityMajorService;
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
@RequestMapping("/opportunity-majors")
@RequiredArgsConstructor
public class InsertOpportunityMajorController {

	private final InsertOpportunityMajorService insertOpportunityMajorService;
	private final FindAllOpportunitiesService findAllOpportunitiesService;
	private final FindAllMajorsService findAllMajorsService;

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("opportunityMajorForm", new OpportunityMajorForm());
		addDropdownOptions(model);
		return "opportunity-majors/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("opportunityMajorForm") OpportunityMajorForm opportunityMajorForm,
			BindingResult bindingResult, Model model) {
		if (!bindingResult.hasErrors()) {
			try {
				insertOpportunityMajorService.insert(opportunityMajorForm);
				return "redirect:/opportunity-majors";
			}
			catch (StudentFormException ex) {
				if (ex.getField() == null) {
					bindingResult.reject("opportunityMajor.notSaved", ex.getMessage());
				}
				else {
					bindingResult.rejectValue(ex.getField(), "opportunityMajor.invalid", ex.getMessage());
				}
			}
		}
		addDropdownOptions(model);
		return "opportunity-majors/form";
	}

	private void addDropdownOptions(Model model) {
		model.addAttribute("opportunities", findAllOpportunitiesService.findAll());
		model.addAttribute("majors", findAllMajorsService.findAll());
	}

}
