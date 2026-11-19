package com.montasaf.Controller.User;

import com.montasaf.Entity.User;
import com.montasaf.Exception.RoleChangeNotAllowedException;
import com.montasaf.Service.User.DemoteToUserService;
import com.montasaf.Service.User.FindDepartmentAdminsService;
import com.montasaf.Service.User.PromoteToSuperAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/* Everything here is under /users/**, which SecurityConfig limits to SUPER_ADMIN, so the page and both
  role changes are closed to anyone else. */
@Controller
@RequestMapping("/users/department-admins")
@RequiredArgsConstructor
public class ManageDepartmentAdminsController {

	private final FindDepartmentAdminsService findDepartmentAdminsService;
	private final PromoteToSuperAdminService promoteToSuperAdminService;
	private final DemoteToUserService demoteToUserService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("departmentAdmins", findDepartmentAdminsService.findAll());
		return "users/department-admins";
	}

	@PostMapping("/{id}/promote")
	public String promote(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
		try {
			User user = promoteToSuperAdminService.promote(id);
			redirectAttributes.addFlashAttribute("successMessage",
					user.getFullName() + " is now a super admin.");
		}
		catch (RoleChangeNotAllowedException | IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/users/department-admins";
	}

	@PostMapping("/{id}/demote")
	public String demote(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
		try {
			User user = demoteToUserService.demote(id);
			redirectAttributes.addFlashAttribute("successMessage",
					user.getFullName() + " is now a regular user.");
		}
		catch (RoleChangeNotAllowedException | IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/users/department-admins";
	}

}
