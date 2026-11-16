package com.montasaf.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Without a handler the welcome page would be served straight from templates, so CurrentUserAdvice
// would never run and the navbar would fall back to the email.
@Controller
public class HomeController {

	@GetMapping("/")
	public String home() {
		return "index";
	}

}
