package com.montasaf.Controller.OpportunityMajor;

import com.montasaf.Service.OpportunityMajor.FindAllOpportunityMajorsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/opportunity-majors")
@RequiredArgsConstructor
public class FindAllOpportunityMajorsController {

	private final FindAllOpportunityMajorsService findAllOpportunityMajorsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("opportunityMajors", findAllOpportunityMajorsService.findAll());
		return "opportunity-majors/list";
	}

}
