package com.montasaf.Controller.User;

import com.montasaf.Service.User.FindAllUsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class FindAllUsersController {

	private final FindAllUsersService findAllUsersService;

	@GetMapping
	public String list(Model model) {
		model.addAttribute("users", findAllUsersService.findAll());
		return "users/list";
	}

}
