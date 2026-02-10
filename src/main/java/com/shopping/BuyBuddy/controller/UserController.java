package com.shopping.BuyBuddy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopping.BuyBuddy.constant.AuthConstants;
import com.shopping.BuyBuddy.dto.RegisterUserResponseDTO;
import com.shopping.BuyBuddy.payload.ApiResponse;
import com.shopping.BuyBuddy.pojo.UpdateRequest;
import com.shopping.BuyBuddy.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user")
public class UserController {
	
	@Autowired
	private UserService userService;

	@GetMapping("/get")
	@PreAuthorize("hasRole('USER')")
	public String getMessage() {
		return "Welcome to the user panel......!";
	} 
	
	
	 
	@PutMapping("/update/{userId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?> updateUser(@Valid @RequestBody UpdateRequest request,@PathVariable Long userId){
		RegisterUserResponseDTO updateUserDetails = userService.updateUserDetails(request, userId);
		ApiResponse<?> apiResponse = new ApiResponse<>(true, AuthConstants.USER_UPDATED_SUCCESS, updateUserDetails);
		return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
	}
	
}
