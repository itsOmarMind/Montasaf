package com.montasaf.Controller.Auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class AccessDeniedController {

	// Spring Security forwards a denied request here with its original method, so POST must be accepted too.
	@RequestMapping("/access-denied")
	public String accessDenied() {
		return "access-denied";
	}

}
