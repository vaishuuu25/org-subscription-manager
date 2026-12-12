package com.example.subscriptionmanager.auth;

import com.example.subscriptionmanager.exception.InvalidEmailOrPasswordException;
import com.example.subscriptionmanager.security.JwtUtil;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
        Optional<User> optionalUser=userRepository.findByEmailAndActiveIsTrue(loginRequest.getEmail());
        if(!optionalUser.isPresent()){
            throw new InvalidEmailOrPasswordException();
        }
        User user=optionalUser.get();
        String inputPassword=loginRequest.getPassword();
        String actualPassword=user.getPasswordHash();
        if(passwordEncoder.matches(inputPassword,actualPassword)){
            return jwtUtil.generateToken(user.getId()
                    ,user.getOrganisation().getId(),user.getRole());
        }
        throw new InvalidEmailOrPasswordException();
    }
}
