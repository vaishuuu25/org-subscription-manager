package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.exception.OrganisationNotFoundException;
import com.example.subscriptionmanager.organisation.Organisation;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private  final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;

    public UserService(EntityManager entityManager, PasswordEncoder passwordEncoder) {
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
        public CreateUserResponse createUser(CreateUserRequest userRequest, Long organisationId){

        Organisation organisation=entityManager.find(Organisation.class,organisationId);

        if(organisation==null){
            throw new OrganisationNotFoundException();
        }
        User user=new User(userRequest.getName(), userRequest.getEmail(),
                    passwordEncoder.encode(userRequest.getTemporaryPassword()),
                    organisation);

        entityManager.persist(user);

        CreateUserResponse userResponse=new CreateUserResponse(user.getId(), user.getName(), user.getEmail(),
                    user.getRole(), organisationId);

        return userResponse;
        }
}
