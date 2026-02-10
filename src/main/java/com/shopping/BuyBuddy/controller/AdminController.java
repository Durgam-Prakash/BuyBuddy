package com.shopping.BuyBuddy.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

	@GetMapping("/getdetails")
	public String getAdminDetails() {
		return "This is ADMIN Panel";
	}
}
