package com.shopping.BuyBuddy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopping.BuyBuddy.constant.AuthConstants;
import com.shopping.BuyBuddy.dto.UsersResponseDTO;
import com.shopping.BuyBuddy.payload.ApiResponse;
import com.shopping.BuyBuddy.service.UserService;

@RestController
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private UserService userService;
	
	@GetMapping("/getdetails")
	@PreAuthorize("hasRole('ADMIN')")
	public String getAdminDetails() {
		return "This is ADMIN Panel";
	}
	
	
	@GetMapping("/getAll-users")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> getAllUsers(@RequestParam(defaultValue = "1") int page,@RequestParam(defaultValue = "10") int size){
	   
		Pageable pageable = PageRequest.of(page, size);
		Page<UsersResponseDTO> allUsers = userService.getAllUsers(pageable);
		
		ApiResponse<?> apiResponse = new ApiResponse<>(true, AuthConstants.FETCHING_ALL_USERS, allUsers);
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
}
