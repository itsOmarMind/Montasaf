package com.montasaf.Controller.Application;

import com.montasaf.Exception.ReviewNotAllowedException;
import com.montasaf.Service.Application.AcceptApplicationService;
import com.montasaf.Service.Application.FindAllApplicationsService;
import com.montasaf.Service.Application.RejectApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
public class FindAllApplicationsController {

	private final FindAllApplicationsService findAllApplicationsService;
	private final AcceptApplicationService acceptApplicationService;
	private final RejectApplicationService rejectApplicationService;

	@GetMapping
	public String list(Authentication authentication, Model model) {
		model.addAttribute("applications", findAllApplicationsService.findVisibleTo(authentication.getName()));
		model.addAttribute("acceptedCounts", findAllApplicationsService.findAcceptedCounts());
		return "applications/list";
	}

	/* The reviewer is taken from the login, never from the request. The service repeats the department
	  and status checks, so a POST sent by hand gets no further than one sent from the page. */
	@PostMapping("/{id}/accept")
	public String accept(@PathVariable Integer id,
			@RequestParam(required = false) String adminNotes,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {
		try {
			acceptApplicationService.accept(id, authentication.getName(), adminNotes);
			redirectAttributes.addFlashAttribute("successMessage", "Application accepted.");
		}
		catch (ReviewNotAllowedException | IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/applications";
	}

	@PostMapping("/{id}/reject")
	public String reject(@PathVariable Integer id,
			@RequestParam(required = false) String adminNotes,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {
		try {
			rejectApplicationService.reject(id, authentication.getName(), adminNotes);
			redirectAttributes.addFlashAttribute("successMessage", "Application rejected.");
		}
		catch (ReviewNotAllowedException | IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/applications";
	}

}
