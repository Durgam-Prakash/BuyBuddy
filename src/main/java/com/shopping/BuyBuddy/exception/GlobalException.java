package com.shopping.BuyBuddy.exception;

import java.util.HashMap;
import java.util.Map;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.shopping.BuyBuddy.payload.ApiResponse;

@ControllerAdvice
public class GlobalException {

//	@ExceptionHandler(MethodArgumentNotValidException.class)
//	public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex){
//		Map<String, String> errors = new HashMap<>();
//		ex.getBindingResult().getFieldErrors().forEach(error->{
//			errors.put(error.getField(), error.getDefaultMessage());
//			
//			});
//		
//		Map<String, Object> response = new HashMap<>();
//		response.put("Message", "Unable to Process Your Request");
//		response.put("Status", "Failed");
//		response.put("Errors", errors);
//		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//		
//	}
//	
//	
//	@ExceptionHandler(Exception.class)
//	public ResponseEntity<?> handleGenericException(Exception ex){
//		
//		Map<String, String> response = new HashMap<>();
//		response.put("Result", "Failed");
//		response.put("Message", ex.getMessage());
//		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//		
//	}
	
	
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex){
		Map<String, String> errorsMap = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(error->{
			errorsMap.put(error.getField(), error.getDefaultMessage());
			
			});
		
		ApiResponse<Map<String, String>> response = new ApiResponse<>(false,ExceptionConstants.API_FAILED,errorsMap);
		
		 
		return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST); 
		
	}
	
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<String>> handleGenericException(Exception ex){
		
		ApiResponse<String> response = new ApiResponse<>(false,ExceptionConstants.UNABLE_TO_PROCESS_REUQEST,ex.getMessage());
		return new ResponseEntity<>(response,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
}
