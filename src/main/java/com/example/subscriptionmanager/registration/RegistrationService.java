package com.example.subscriptionmanager.registration;

import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import com.example.subscriptionmanager.user.dto.RegisterRequest;
import com.example.subscriptionmanager.user.dto.RegisterResponse;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Service
public class RegistrationService {

    private final EntityManager entityManager;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public  RegistrationService(UserRepository userRepository,PasswordEncoder passwordEncoder,EntityManager entityManager){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.entityManager=entityManager;
    }

    @Transactional
    public RegisterResponse registerOrganisation(RegisterRequest registerRequest){
        Optional<User> userFound=userRepository.findByEmail(registerRequest.getEmail());
        if(userFound.isPresent()){
            throw new EmailAlreadyExistsException("User with email "+registerRequest.getEmail()+" already exists.");
        }

        Organisation organisation=new Organisation(registerRequest.getOrganisationName(),
                registerRequest.getCurrency());
        entityManager.persist(organisation);

        User user=new User(registerRequest.getUserName(),registerRequest.getEmail(),
                passwordEncoder.encode(registerRequest.getPassword()),organisation);
        user.makeAdmin();
        entityManager.persist(user);

        RegisterResponse registerResponse=new RegisterResponse(user.getId(), user.getName(),
                user.getEmail(), user.getRole(),
                organisation.getId(),organisation.getName(),organisation.getCurrency());
        return registerResponse;

    }
}
