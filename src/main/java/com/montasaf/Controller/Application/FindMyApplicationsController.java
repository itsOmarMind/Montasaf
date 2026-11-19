package com.montasaf.Controller.Application;

import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.UserRepository;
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
	private final UserRepository userRepository;

	/* Only students have applications of their own. The role hierarchy in SecurityConfig makes
	  hasRole('USER') true for admins as well, so the exact role is checked here. */
	@GetMapping("/my")
	public String my(Authentication authentication, Model model) {
		User user = userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
		if (user == null || user.getRole() != UserRole.USER) {
			return "redirect:/access-denied";
		}

		model.addAttribute("applications", findMyApplicationsService.findByUserEmail(authentication.getName()));
		return "applications/my";
	}

}
