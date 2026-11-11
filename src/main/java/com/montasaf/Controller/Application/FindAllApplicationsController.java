package com.montasaf.Controller.Application;

import com.montasaf.Service.Application.FindAllApplicationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
public class FindAllApplicationsController {

	private final FindAllApplicationsService findAllApplicationsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("applications", findAllApplicationsService.findAll());
		return "applications/list";
	}

}
