package com.montasaf.Controller.Application;

import com.montasaf.Service.Application.FindMyApplicationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
public class FindMyApplicationsController {

	private final FindMyApplicationsService findMyApplicationsService;

	@GetMapping("/my")
	public String my(Authentication authentication, Model model) {
		model.addAttribute("applications", findMyApplicationsService.findByUserEmail(authentication.getName()));
		return "applications/my";
	}

}
