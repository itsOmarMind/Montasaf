package com.montasaf.Controller.User;

import com.montasaf.Dto.User.UserForm;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.User.InsertUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class InsertUserController {

	private final InsertUserService insertUserService;

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("userForm", new UserForm());
		return "users/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("userForm") UserForm userForm, BindingResult bindingResult) {
		if (!bindingResult.hasErrors()) {
			try {
				insertUserService.insert(userForm);
				return "redirect:/users";
			}
			catch (StudentFormException ex) {
				if (ex.getField() == null) {
					bindingResult.reject("user.notSaved", ex.getMessage());
				}
				else {
					bindingResult.rejectValue(ex.getField(), "user.invalid", ex.getMessage());
				}
			}
		}
		return "users/form";
	}

}
