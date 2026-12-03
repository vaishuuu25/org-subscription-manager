package com.example.subscriptionmanager.auth;

import com.example.subscriptionmanager.exception.InvalidEmailOrPasswordException;
import com.example.subscriptionmanager.security.JwtUtil;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepository userRepository,JwtUtil jwtUtil,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.jwtUtil=jwtUtil;
        this.passwordEncoder=passwordEncoder;
    }


    public String loginUser(LoginRequest loginRequest){
        Optional<User> user=userRepository.findByEmail(loginRequest.getEmail());
        if(!user.isPresent()){
            throw new InvalidEmailOrPasswordException();
        }
        String inputPassword=loginRequest.getPassword();
        String actualPassword=user.get().getPasswordHash();
        if(passwordEncoder.matches(inputPassword,actualPassword)){
            return jwtUtil.generateToken(user.get().getId());
        }
        throw new InvalidEmailOrPasswordException();
    }
}
