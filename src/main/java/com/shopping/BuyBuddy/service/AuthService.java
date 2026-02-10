package com.shopping.BuyBuddy.service;

import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopping.BuyBuddy.constant.AuthConstants;
import com.shopping.BuyBuddy.dto.LoginUserResponseDTO;
import com.shopping.BuyBuddy.dto.RegisterUserResponseDTO;
import com.shopping.BuyBuddy.entity.User;
import com.shopping.BuyBuddy.enums.Role;
import com.shopping.BuyBuddy.exception.InvalidPasswordException;
import com.shopping.BuyBuddy.exception.InvalidTokenException;
import com.shopping.BuyBuddy.exception.UserAlreadyExistException;
import com.shopping.BuyBuddy.exception.UserNotFoundException;
import com.shopping.BuyBuddy.pojo.ForgotPasswordSendOtpRequest;
import com.shopping.BuyBuddy.pojo.LoginUserRequest;
import com.shopping.BuyBuddy.pojo.PasswordUpdateAfterReset;
import com.shopping.BuyBuddy.pojo.RegisterUserRequest;
import com.shopping.BuyBuddy.repository.UserRepository;
import com.shopping.BuyBuddy.util.AuthUtility;
import com.shopping.BuyBuddy.util.JwtUtil;

@Service
public class AuthService {
	
	
	private final UserRepository userRepository;	
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	private final JwtUtil jwtUtil;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService,
			JwtUtil jwtUtil) {
		super();
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.emailService = emailService;
		this.jwtUtil = jwtUtil;
	}



	@Value("${jwt.access-expiration-ms}")
	private long accessTokenExpiration;

	@Value("${jwt.refresh-expiration-ms}")
	private long refreshTokenExpiration;
	
	@Value("${spring.mail.username}")
	private String FROM_EMAIL; 
	
	@Transactional 
	public RegisterUserResponseDTO registerUser(RegisterUserRequest request) {
		 
		Optional<User> byUserEmail = userRepository.findByUserEmail(request.getUserEmail());
		
		if(byUserEmail.isPresent()) {
			throw new UserAlreadyExistException(AuthConstants.EXCEPTION_USER_ALREADY_EXISTS);
		} 

		
		User user = new User();
		
		user.setUserName(request.getUserName().trim());
		user.setUserEmail(request.getUserEmail().trim());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole(Role.USER);
		user.setMobile(request.getMobile().trim());
		User savedUser = userRepository.save(user);
		
		return new RegisterUserResponseDTO(savedUser.getId(),
				savedUser.getUserName(),
				savedUser.getUserEmail(),
				savedUser.getRole(),
				savedUser.getMobile(),
				savedUser.getCreatedOn(),
				savedUser.getUpdatedOn());
		
	}
	
	
	@Transactional 
	public LoginUserResponseDTO loginUser(LoginUserRequest request) {
		
		
		Optional<User> byUserEmail = userRepository.findByUserEmail(request.getUserEmail());
		
		if(byUserEmail.isEmpty()) {
			throw new UserNotFoundException(AuthConstants.USER_NOT_FOUND_BY_EMAIL);
		}
		
		
		User user = byUserEmail.get();
		
		if(!user.isAccountActive()) {
			throw new IllegalStateException("Account is inactive");
		}
		
		if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new InvalidPasswordException(AuthConstants.ERROR_PASSWORD_INVALID);
		}
		
		user.updateLastLogin();
		
		// Generate access token (15 minutes) and refresh token (7 days)
		String accessToken = jwtUtil.generateToken(user.getUserEmail(), user.getRole().name(),"ACCESS",accessTokenExpiration);
		String refreshToken = jwtUtil.generateToken(user.getUserEmail(), user.getRole().name(),"REFRESH",refreshTokenExpiration);
		
		 // Save refresh token in DB
		user.setRefreshToken(refreshToken);
		userRepository.save(user);
		
		
		
		return new LoginUserResponseDTO(user.getId(),
				user.getUserName(),
				user.getUserEmail(),
				user.getRole(),
				user.getCreatedOn(),
				user.getUpdatedOn(),
				accessToken,
				refreshToken);
				 
	}
	 
	
	
	@Transactional
	public LoginUserResponseDTO refreshToken(String refreshToken) {
		
		if(!jwtUtil.validateToken(refreshToken) ) {
			throw new InvalidTokenException("Invalid refresh token");
		}
		
		String email = jwtUtil.extractUserName(refreshToken);
		
		User user = userRepository.findByUserEmail(email)
		.orElseThrow(()-> new UserNotFoundException(AuthConstants.USER_NOT_FOUND_BY_EMAIL));
		
	
		if(!refreshToken.equals(user.getRefreshToken())) {
			throw new InvalidTokenException("Refresh token does not match ");
		}
		
		String newAccessToken = jwtUtil.generateToken(user.getUserEmail(), user.getRole().name(), "ACCESS", accessTokenExpiration);
        String newRefreshToken = jwtUtil.generateToken(user.getUserEmail(), user.getRole().name(), "REFRESH", refreshTokenExpiration);

        user.setRefreshToken(newRefreshToken);
        userRepository.save(user);
			
		return new LoginUserResponseDTO(
				user.getId(),
				user.getUserName(),
				user.getUserEmail(),
				user.getRole(),
				user.getCreatedOn(),
				user.getUpdatedOn(), 
				newAccessToken,
				newRefreshToken);
		
	}
	
	 
	
	
	@Transactional
	public void logout(String refreshToken) {
		
		if(!jwtUtil.validateToken(refreshToken) || !jwtUtil.validateTokenType(refreshToken, "REFRESH")) {
			return;
		}
		
		String email = jwtUtil.extractUserName(refreshToken);
		
		User user = userRepository.findByUserEmail(email).orElse(null);
		
		if(user!= null) {
			user.setRefreshToken(null);
			userRepository.save(user);
			
		}
	}
	 
	
	
	@Transactional
	public void forgotPasswordSendOtp(ForgotPasswordSendOtpRequest sendOTP) {
		 User user = userRepository.findByUserEmail(sendOTP.getUserEmail())
		      .orElseThrow(()-> new UserNotFoundException(AuthConstants.USER_NOT_FOUND_BY_EMAIL));
		
		
		int otp = AuthUtility.generateOtp();
		String hashedOtp = AuthUtility.hashOtp(otp);
		
		
		Date expiration = new Date(System.currentTimeMillis() + 10 * 60 *1000);
		
		
		user.setOtpHash(hashedOtp);
		user.setOtpExpiration(expiration);
		userRepository.save(user);
		
		
		String emailBody =  String.format(
				"Hi %s,\n\nUse the following OTP to reset your password. It will expire in 10 minutes.\n\nOTP: %d\n\nThank you!",
				user.getUserName(),
				otp
				);
		try {
			emailService.sendPainMail(FROM_EMAIL, user.getUserEmail(), AuthConstants.OTP_FOR_RESET_PASSWORD, emailBody);
		} catch (Exception e) {
			
			throw new RuntimeException("Failed to send OTP email");
		}
		
		
	}
	
	
	
	@Transactional
	public void resetPassword(PasswordUpdateAfterReset reset) {
		
		User user = userRepository.findByUserEmail(reset.getUserEmail())
		.orElseThrow(()-> new UserNotFoundException(AuthConstants.USER_NOT_FOUND_BY_EMAIL));
		
		if(user.getOtpExpiration() == null || user.getOtpExpiration().before(new Date())) {
			throw new InvalidTokenException("OTP has expired");
		}
		
		if(!AuthUtility.verifyOtp(reset.getOtp(), user.getOtpHash())) {
			throw new InvalidTokenException("invalid otp");
		}
		
		user.setPassword(passwordEncoder.encode(reset.getPassword()));
		user.setOtpHash(null); 
		user.setOtpExpiration(null);
		userRepository.save(user);
	}
	
     

}
