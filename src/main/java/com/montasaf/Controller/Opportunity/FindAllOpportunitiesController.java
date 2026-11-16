package com.montasaf.Controller.Opportunity;

import com.montasaf.Service.Application.FindAppliedOpportunityIdsService;
import com.montasaf.Service.Opportunity.FindAllOpportunitiesService;
import com.montasaf.Service.OpportunityMajor.FindMajorNamesByOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/opportunities")
@RequiredArgsConstructor
public class FindAllOpportunitiesController {

	private final FindAllOpportunitiesService findAllOpportunitiesService;
	private final FindMajorNamesByOpportunityService findMajorNamesByOpportunityService;
	private final FindAppliedOpportunityIdsService findAppliedOpportunityIdsService;

	@GetMapping
	public String list(Authentication authentication, Model model) {
		model.addAttribute("opportunities", findAllOpportunitiesService.findAll());
		model.addAttribute("majorNamesByOpportunity", findMajorNamesByOpportunityService.findAll());
		// Lets the page show "Applied" instead of the Apply button.
		model.addAttribute("appliedOpportunityIds", findAppliedOpportunityIdsService
				.findByUserEmail(authentication == null ? null : authentication.getName()));
		return "opportunities/list";
	}

}
