package com.montasaf.Controller.Application;

import com.montasaf.Exception.ApplicationNotAllowedException;
import com.montasaf.Service.Application.ApplyForOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/opportunities")
@RequiredArgsConstructor
public class ApplyForOpportunityController {

	private final ApplyForOpportunityService applyForOpportunityService;

	/* The applicant is always the logged-in user. No user ID is read from the request, so nobody can
	  apply on someone else's behalf. */
	@PostMapping("/{id}/apply")
	public String apply(@PathVariable Integer id, Authentication authentication,
			RedirectAttributes redirectAttributes) {
		try {
			applyForOpportunityService.apply(id, authentication.getName());
		}
		catch (ApplicationNotAllowedException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/opportunities";
		}

		redirectAttributes.addFlashAttribute("successMessage", "Your application has been submitted.");
		return "redirect:/applications/my";
	}

}
