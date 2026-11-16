package com.montasaf.Controller.Auth;

import com.montasaf.Dto.Auth.RegisterForm;
import com.montasaf.Exception.EmailAlreadyInUseException;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Major.FindAllMajorsService;
import com.montasaf.Service.University.FindAllUniversitiesService;
import com.montasaf.Service.User.InsertUserService;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegisterController {

	private final InsertUserService insertUserService;
	private final FindAllUniversitiesService findAllUniversitiesService;
	private final FindAllMajorsService findAllMajorsService;

	@GetMapping
	public String showRegisterForm(Model model) {
		model.addAttribute("registerForm", new RegisterForm());
		addDropdownOptions(model);
		return "register";
	}

	@PostMapping
	public String register(@Valid @ModelAttribute("registerForm") RegisterForm registerForm, BindingResult bindingResult,
			Model model) {
		if (!Objects.equals(registerForm.getPassword(), registerForm.getConfirmPassword())) {
			model.addAttribute("confirmPasswordError", "Passwords do not match.");
		}
		if (bindingResult.hasErrors() || model.containsAttribute("confirmPasswordError")) {
			addDropdownOptions(model);
			return "register";
		}

		try {
			insertUserService.registerUser(registerForm);
		}
		catch (EmailAlreadyInUseException ex) {
			model.addAttribute("emailError", ex.getMessage());
			addDropdownOptions(model);
			return "register";
		}
		catch (StudentFormException ex) {
			bindingResult.rejectValue(ex.getField(), "register.invalid", ex.getMessage());
			addDropdownOptions(model);
			return "register";
		}
		return "redirect:/register/success";
	}

	@GetMapping("/success")
	public String success() {
		return "register-success";
	}

	private void addDropdownOptions(Model model) {
		model.addAttribute("universities", findAllUniversitiesService.findAll());
		model.addAttribute("majors", findAllMajorsService.findAll());
	}

}
