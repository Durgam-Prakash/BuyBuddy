package com.shopping.BuyBuddy.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.shopping.BuyBuddy.constant.AuthConstants;
import com.shopping.BuyBuddy.dto.RegisterUserResponseDTO;
import com.shopping.BuyBuddy.dto.UsersResponseDTO;
import com.shopping.BuyBuddy.entity.User;
import com.shopping.BuyBuddy.exception.UserNotFoundException;
import com.shopping.BuyBuddy.pojo.UpdateRequest;
import com.shopping.BuyBuddy.repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	
	public Page<UsersResponseDTO> getAllUsers(Pageable pageable) {
	    return userRepository.findAll(pageable)
	            .map(user -> new UsersResponseDTO(
	                    user.getId(),
	                    user.getUserName(),
	                    user.getUserEmail(),
	                    user.getRole(),
	                    user.getMobile(),
	                    user.isAccountActive(),
	                    user.getCreatedOn(),
	                    user.getUpdatedOn()
	            ));
	}
	
	
	
	
	public RegisterUserResponseDTO updateUserDetails(UpdateRequest request, Long userId) {

	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new UserNotFoundException(AuthConstants.USER_NOT_FOUND_BY_ID));

	    if (request.getUserName() != null) {
            user.setUserName(request.getUserName());
        }

        if (request.getMobile() != null) {
            user.setMobile(request.getMobile());
        }
	    user.setUpdatedOn(LocalDateTime.now());


	    User updatedUser = userRepository.save(user);

	    return new RegisterUserResponseDTO(
	            updatedUser.getId(),
	            updatedUser.getUserName(),
	            updatedUser.getUserEmail(),
	            updatedUser.getRole(),
	            updatedUser.getMobile(),
	            updatedUser.getCreatedOn(),
	            updatedUser.getUpdatedOn()
	    );
	}


}
