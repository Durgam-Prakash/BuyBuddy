package com.shopping.BuyBuddy.util;

import java.security.SecureRandom;

public class AuthUtility {

	private static final SecureRandom random = new SecureRandom();
	
	
	public static int generateOtp() {
		return 100000 + random.nextInt(999999);
	}
	
	
	public static String hashOtp(int otp) {
	  return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(String.valueOf(otp));
	}
	
	public static boolean verifyOtp(String rawOtp, String hashedOtp) {
		return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().matches(rawOtp, hashedOtp);
	}
}
