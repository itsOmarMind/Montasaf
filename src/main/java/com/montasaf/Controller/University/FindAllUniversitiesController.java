package com.montasaf.Controller.University;

import com.montasaf.Service.University.FindAllUniversitiesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/universities")
@RequiredArgsConstructor
public class FindAllUniversitiesController {

	private final FindAllUniversitiesService findAllUniversitiesService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("universities", findAllUniversitiesService.findAll());
		return "universities/list";
	}

}
