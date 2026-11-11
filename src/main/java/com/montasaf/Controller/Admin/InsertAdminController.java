package com.montasaf.Controller.Admin;

import com.montasaf.Dto.Admin.AdminForm;
import com.montasaf.Enums.AdminRole;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.Admin.InsertAdminService;
import com.montasaf.Service.Department.FindAllDepartmentsService;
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
@RequestMapping("/admins")
@RequiredArgsConstructor
public class InsertAdminController {

	private final InsertAdminService insertAdminService;
	private final FindAllDepartmentsService findAllDepartmentsService;

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("adminForm", new AdminForm());
		addDropdownOptions(model);
		return "admins/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("adminForm") AdminForm adminForm, BindingResult bindingResult,
			Model model) {
		if (!bindingResult.hasErrors()) {
			try {
				insertAdminService.insert(adminForm);
				return "redirect:/admins";
			}
			catch (StudentFormException ex) {
				if (ex.getField() == null) {
					bindingResult.reject("admin.notSaved", ex.getMessage());
				}
				else {
					bindingResult.rejectValue(ex.getField(), "admin.invalid", ex.getMessage());
				}
			}
		}
		addDropdownOptions(model);
		return "admins/form";
	}

	private void addDropdownOptions(Model model) {
		model.addAttribute("departments", findAllDepartmentsService.findAll());
		model.addAttribute("roles", AdminRole.values());
	}

}
