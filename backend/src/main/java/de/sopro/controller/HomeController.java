package de.sopro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

	// Value is overridden via injection from file application.properties
	@Value("${home.welcome}")
	private String message = "dummy";

	// Returns HTML page created from populated model and template home.html
	@GetMapping("/")
	public String showHome(Model model) {
		model.addAttribute("message", message);
		return "home";
	}

}
