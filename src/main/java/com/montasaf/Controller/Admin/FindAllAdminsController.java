package com.montasaf.Controller.Admin;

import com.montasaf.Service.Admin.FindAllAdminsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admins")
@RequiredArgsConstructor
public class FindAllAdminsController {

	private final FindAllAdminsService findAllAdminsService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("admins", findAllAdminsService.findAll());
		return "admins/list";
	}

}
