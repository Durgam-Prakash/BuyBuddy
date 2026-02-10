package com.shopping.BuyBuddy.dto;

import java.time.LocalDateTime;

import com.shopping.BuyBuddy.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginUserResponseDTO {

	private Long id;
	private String userName;
	private String userEmail;
	private Role role;
	private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private String accessToken;
    private String refreshToken;

}
