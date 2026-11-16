package com.montasaf.Controller.Auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Only shows the page. Spring Security handles the POST to /login.
@Controller
public class LoginController {

	@GetMapping("/login")
	public String login() {
		return "login";
	}

}
