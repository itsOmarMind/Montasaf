package com.montasaf.Controller.Opportunity;

import com.montasaf.Service.Opportunity.FindAllOpportunitiesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/opportunities")
@RequiredArgsConstructor
public class FindAllOpportunitiesController {

	private final FindAllOpportunitiesService findAllOpportunitiesService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("opportunities", findAllOpportunitiesService.findAll());
		return "opportunities/list";
	}

}
