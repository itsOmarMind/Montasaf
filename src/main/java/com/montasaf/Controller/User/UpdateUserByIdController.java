package com.montasaf.Controller.User;

import com.montasaf.Dto.User.UserUpdateForm;
import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Exception.EmailAlreadyInUseException;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Major.FindAllMajorsService;
import com.montasaf.Service.University.FindAllUniversitiesService;
import com.montasaf.Service.User.UpdateUserByIdService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UpdateUserByIdController {

	private final UpdateUserByIdService updateUserByIdService;
	private final UserRepository userRepository;
	private final FindAllUniversitiesService findAllUniversitiesService;
	private final FindAllMajorsService findAllMajorsService;

	@GetMapping("/update/{id}")
	public String showUpdateForm(@PathVariable Integer id, Authentication authentication, Model model) {
		if (!mayEdit(id, authentication)) {
			return "redirect:/access-denied";
		}

		model.addAttribute("user", updateUserByIdService.getUserByIdForUpdate(id));
		model.addAttribute("userId", id);
		addDropdownOptions(model);
		return "users/update-user";
	}

	@PostMapping("/update/{id}")
	public String update(@PathVariable Integer id, @Valid @ModelAttribute("user") UserUpdateForm form,
			BindingResult bindingResult, Authentication authentication, Model model, HttpServletRequest request,
			HttpServletResponse response) {
		if (!mayEdit(id, authentication)) {
			return "redirect:/access-denied";
		}

		model.addAttribute("userId", id);
		if (bindingResult.hasErrors()) {
			addDropdownOptions(model);
			return "users/update-user";
		}

		// Read before saving, so the comparison below sees the email the user logged in with.
		boolean editingSelf = isSelf(id, authentication);
		String newEmail = form.getEmail().strip().toLowerCase(Locale.ROOT);
		boolean emailChanged = !Objects.equals(authentication.getName().strip().toLowerCase(Locale.ROOT), newEmail);

		try {
			updateUserByIdService.updateUser(id, form);
		}
		catch (EmailAlreadyInUseException ex) {
			model.addAttribute("emailError", ex.getMessage());
			addDropdownOptions(model);
			return "users/update-user";
		}
		catch (StudentFormException ex) {
			bindingResult.rejectValue(ex.getField(), "user.invalid", ex.getMessage());
			addDropdownOptions(model);
			return "users/update-user";
		}

		// Login uses the email, so a user who changes their own has to sign in again with the new one.
		if (editingSelf && emailChanged) {
			new SecurityContextLogoutHandler().logout(request, response, authentication);
			return "redirect:/login?emailChanged";
		}

		return isSuperAdmin(authentication) ? "redirect:/users" : "redirect:/";
	}

	// A user may edit only their own account; a SUPER_ADMIN may edit anyone. Enforced here, not by hiding links.
	private boolean mayEdit(Integer id, Authentication authentication) {
		return isSuperAdmin(authentication) || isSelf(id, authentication);
	}

	private boolean isSelf(Integer id, Authentication authentication) {
		if (authentication == null) {
			return false;
		}
		return userRepository.findByEmailIgnoreCase(authentication.getName())
				.map(User::getUserId)
				.filter(ownId -> Objects.equals(ownId, id))
				.isPresent();
	}

	private boolean isSuperAdmin(Authentication authentication) {
		if (authentication == null) {
			return false;
		}
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_" + UserRole.SUPER_ADMIN.name()));
	}

	private void addDropdownOptions(Model model) {
		model.addAttribute("universities", findAllUniversitiesService.findAll());
		model.addAttribute("majors", findAllMajorsService.findAll());
	}

}
