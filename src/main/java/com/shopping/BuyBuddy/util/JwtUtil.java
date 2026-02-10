package com.shopping.BuyBuddy.util;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component
public class JwtUtil {
	
	
	@Value("${jwt.secret}")
	private String SECRET_KEY;
	 
	private Key getSignInKey() {
		return Keys.hmacShaKeyFor(SECRET_KEY.trim().getBytes());
		
	}
	
	
	public String generateToken(String userEmail,String type, String role,long expirationMillis) {
		
		return Jwts.builder() 
				.setSubject(userEmail) 
				.claim("role", role)
				.claim("type", type)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis()+expirationMillis))
				.signWith(getSignInKey(),SignatureAlgorithm.HS256)
				.compact();
	}
	 
	
	
	public String extractUserName(String token) {
		return parseToken(token).getBody().getSubject();
	}
	
	public String extractRole(String token) {
		return (String) parseToken(token).getBody().get("role");
	}
	
	  // Extract token type
    public String extractTokenType(String token) {
        return (String) parseToken(token).getBody().get("type");
    }
	
	
	public boolean validateToken(String token) {
		try {
			parseToken(token);
			return true;
		} catch (JwtException e) {
			
			return false;
		}
	}
	
	
	 // Validate token and type
    public boolean validateTokenType(String token, String expectedType) {
        try {
            String actualType = extractTokenType(token);
            return expectedType.equals(actualType);
        } catch (JwtException e) {
            return false;
        }
    }
	
	
	private Jws<Claims> parseToken(String token){
		return Jwts.parserBuilder()
				.setSigningKey(getSignInKey())
				.build()
				.parseClaimsJws(token);
	} 
	
	
    @PostConstruct
    public void checkSecretLength() {
        if (SECRET_KEY == null || SECRET_KEY.length() < 32)
            throw new IllegalStateException("JWT secret too short! Must be at least 32 characters.");
    }
	 
	 

}
