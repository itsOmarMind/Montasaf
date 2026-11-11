package com.montasaf.Controller.Opportunity;

import com.montasaf.Dto.Opportunity.OpportunityForm;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Department.FindAllDepartmentsService;
import com.montasaf.Service.Opportunity.InsertOpportunityService;
import com.montasaf.Service.User.FindOpportunityCreatorsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/opportunities")
@RequiredArgsConstructor
public class InsertOpportunityController {

	private final InsertOpportunityService insertOpportunityService;
	private final FindAllDepartmentsService findAllDepartmentsService;
	private final FindOpportunityCreatorsService findOpportunityCreatorsService;

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("opportunityForm", new OpportunityForm());
		addDropdownOptions(model);
		return "opportunities/form";
	}

	// TODO: Replace the createdByAdminId request parameter with the logged-in admin once login exists.
	@PostMapping
	public String create(@Valid @ModelAttribute("opportunityForm") OpportunityForm opportunityForm,
			BindingResult bindingResult, @RequestParam(name = "createdByAdminId", required = false) Integer createdByAdminId,
			Model model) {
		if (!bindingResult.hasErrors()) {
			try {
				insertOpportunityService.insert(opportunityForm, createdByAdminId);
				return "redirect:/opportunities";
			}
			catch (StudentFormException ex) {
				if (ex.getField() == null) {
					bindingResult.reject("opportunity.notSaved", ex.getMessage());
				}
				else {
					bindingResult.rejectValue(ex.getField(), "opportunity.invalid", ex.getMessage());
				}
			}
		}
		model.addAttribute("createdByAdminId", createdByAdminId);
		addDropdownOptions(model);
		return "opportunities/form";
	}

	private void addDropdownOptions(Model model) {
		model.addAttribute("departments", findAllDepartmentsService.findAll());
		model.addAttribute("admins", findOpportunityCreatorsService.findAll());
	}

}
