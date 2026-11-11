package com.montasaf.Controller.Major;

import com.montasaf.Service.Major.FindAllMajorsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/majors")
@RequiredArgsConstructor
public class FindAllMajorsController {

	private final FindAllMajorsService findAllMajorsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("majors", findAllMajorsService.findAll());
		return "majors/list";
	}

}
