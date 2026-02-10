package com.shopping.BuyBuddy.exception;

public class UserAlreadyExistException extends RuntimeException{

	public UserAlreadyExistException(String message) {
		super(message);
	}
}
