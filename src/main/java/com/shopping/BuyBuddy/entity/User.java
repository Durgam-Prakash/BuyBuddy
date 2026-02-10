package com.shopping.BuyBuddy.entity;

import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shopping.BuyBuddy.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String userName;
	
	@Column(nullable = false,unique = true)
	private String userEmail;
	
	@Column(nullable = false)
	@JsonIgnore
	private String password;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private Role role = Role.USER;
	
	@Column(nullable = false)
	private boolean accountActive = true;
	
	@Column(nullable = false)
	private String mobile;
	
	
	@Column(name = "otp_hash")
	private String otpHash;

	@Column(name = "otp_expiration")
	private Date otpExpiration;

	
	@Column(nullable = false)
	private LocalDateTime createdOn;
	
	@Column(nullable = false)
	private LocalDateTime updatedOn;
	
	@Column(nullable = true)
	private LocalDateTime lastLogin;
	
	
	private String refreshToken;
	
	
	
	@PrePersist
	protected void createdOn() {
		this.createdOn=LocalDateTime.now();
		this.updatedOn=LocalDateTime.now();
	}
	
	
	@PreUpdate
	protected void updatedOn() {
		this.updatedOn=LocalDateTime.now();
	}

	
	public void updateLastLogin() {
	    this.lastLogin = LocalDateTime.now();
	}

	

}
