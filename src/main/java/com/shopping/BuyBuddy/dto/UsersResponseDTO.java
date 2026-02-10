package com.shopping.BuyBuddy.dto;

import java.time.LocalDateTime;

import com.shopping.BuyBuddy.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsersResponseDTO {
	
	private Long id;
	private String userName;
	private String userEmail;
	private Role role;
	private String mobile;
	private boolean accountActive; 
	private LocalDateTime createdOn;
    private LocalDateTime updatedOn;

}
