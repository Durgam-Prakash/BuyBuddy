package com.shopping.BuyBuddy.custom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.shopping.BuyBuddy.constant.AuthConstants;
import com.shopping.BuyBuddy.entity.User;
import com.shopping.BuyBuddy.repository.UserRepository;

@Component
public class CustomUserDetailsService implements UserDetailsService{

	@Autowired 
	private UserRepository userRepository;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		User user = userRepository.findByUserEmail(username).orElseThrow(()->new UsernameNotFoundException(AuthConstants.USER_NOT_FOUND_BY_EMAIL));
		
		return new CustomUserDetails(user);
	}

}
