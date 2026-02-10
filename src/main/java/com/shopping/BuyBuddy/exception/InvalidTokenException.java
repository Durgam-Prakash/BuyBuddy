package com.shopping.BuyBuddy.exception;

import org.apache.commons.lang3.RuntimeEnvironment;

public class InvalidTokenException extends RuntimeException{

	public InvalidTokenException(String message) {
		super(message);
	}
}
