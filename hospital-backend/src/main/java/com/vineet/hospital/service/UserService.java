package com.vineet.hospital.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.vineet.hospital.model.User;
import com.vineet.hospital.repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository repo;
	private BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(12);

	public User saveUser(User user) {
		user.setPasswordHash(encoder.encode(user.getPasswordHash()));
		return repo.save(user) ;
		
	}
}