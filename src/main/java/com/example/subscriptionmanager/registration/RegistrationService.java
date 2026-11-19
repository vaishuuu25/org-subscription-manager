package com.example.subscriptionmanager.registration;

import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.dto.RegisterRequest;
import com.example.subscriptionmanager.user.dto.RegisterResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class RegistrationService {

    @PersistenceContext
    private EntityManager entityManager;

    private static final String TEMPORARY_PASSWORD_HASH = "TODO-NOT-A-REAL-HASH";

    @Transactional
    public RegisterResponse registerOrganisation(RegisterRequest registerRequest){
        Organisation organisation=new Organisation(registerRequest.getOrganisationName(),
                registerRequest.getCurrency());
        entityManager.persist(organisation);

        User user=new User(registerRequest.getUserName(),registerRequest.getEmail(),
                TEMPORARY_PASSWORD_HASH,organisation);
        user.makeAdmin();
        entityManager.persist(user);

        RegisterResponse registerResponse=new RegisterResponse(user.getId(), user.getName(),
                user.getEmail(), user.getRole(),
                organisation.getId(),organisation.getName(),organisation.getCurrency());
        return registerResponse;

    }
}
