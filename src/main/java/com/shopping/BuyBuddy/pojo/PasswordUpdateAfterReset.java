package com.shopping.BuyBuddy.pojo;

import com.shopping.BuyBuddy.constant.AuthConstants;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordUpdateAfterReset {

	
	@NotBlank(message = "Email is required")
	@Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")
	private String userEmail;

	@NotBlank(message = "Password is required")
	@Size(min = 6, message = "Password must be at least 6 characters")
	private String password;
	
	@NotBlank(message  = AuthConstants.ERROR_OTP_REQUIRED)
	@Size(min=6, message = AuthConstants.ERROR_OTP_MIN_6_CHARACTERS)
	private String otp; 
}
