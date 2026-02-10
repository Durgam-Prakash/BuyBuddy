package com.shopping.BuyBuddy.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopping.BuyBuddy.constant.AuthConstants;
import com.shopping.BuyBuddy.dto.LoginUserResponseDTO;
import com.shopping.BuyBuddy.dto.RegisterUserResponseDTO;
import com.shopping.BuyBuddy.payload.ApiResponse;
import com.shopping.BuyBuddy.pojo.ForgotPasswordSendOtpRequest;
import com.shopping.BuyBuddy.pojo.LoginUserRequest;
import com.shopping.BuyBuddy.pojo.PasswordUpdateAfterReset;
import com.shopping.BuyBuddy.pojo.RegisterUserRequest;
import com.shopping.BuyBuddy.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthService authService; 
	
	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest ){
		RegisterUserResponseDTO registerUser = authService.registerUser(registerUserRequest);
		ApiResponse<?> apiResponse = new ApiResponse<>(true, AuthConstants.ACCOUNT_CREATED, registerUser);
		return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
	}
	
	
	@PostMapping("/login")	
	public ResponseEntity<?> userLogin(@Valid @RequestBody LoginUserRequest loginUserRequest){
		LoginUserResponseDTO loginUser = authService.loginUser(loginUserRequest); 
		ApiResponse<?> apiResponse = new ApiResponse<>(true, AuthConstants.USER_LOGIN_,loginUser);
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse); 
	}
	
	
	
	
	
	@PostMapping("/refresh-token")
	public ResponseEntity<?>  refreshToken(@RequestBody Map<String, String> request){
		String refreshToken = request.get("refreshToken");
		LoginUserResponseDTO refreshToken2 = authService.refreshToken(refreshToken);
		ApiResponse<?> apiResponse = new ApiResponse<>(true, "token is refreshed ", refreshToken2);
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
	 
	
	@PostMapping("/logout")
	public ResponseEntity<?> logout(@RequestBody Map<String, String> request){
		String refreshToken = request.get("refreshToken");
		authService.logout(refreshToken);
		ApiResponse<?> apiResponse = new ApiResponse<>(true, "Logged out successfully", null);
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse);  
	}
	
	
	@PostMapping("/forgotPassword")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody ForgotPasswordSendOtpRequest sendotp){
		authService.forgotPasswordSendOtp(sendotp);
		ApiResponse<?> apiResponse = new ApiResponse<>(true, AuthConstants.SEND_OTP, "");
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
	
	
	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@Valid @RequestBody PasswordUpdateAfterReset update ){
		authService.resetPassword(update);
		ApiResponse<?> apiResponse = new ApiResponse<>(true, AuthConstants.PASSWORD_UPDATED, null); 
		return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
	}
	 
	
	
	
	
}
