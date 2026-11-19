package com.example.subscriptionmanager.registration;

import com.example.subscriptionmanager.user.Role;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.dto.RegisterRequest;
import com.example.subscriptionmanager.user.dto.RegisterResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;


import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(RegistrationService.class)
public class RegistrationServiceTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void registerOrganisation_whenRequestIsValid_savesOrganisationAndAdminUser(){
        RegisterRequest registerRequest=new RegisterRequest();
        registerRequest.setUserName("dummy");
        registerRequest.setEmail("dummy@gmail.com");
        registerRequest.setPassword("dummy123");
        registerRequest.setOrganisationName("Org");
        registerRequest.setCurrency(Currency.getInstance("INR"));

        RegisterResponse registerResponse=registrationService.registerOrganisation(registerRequest);

        entityManager.flush();
        entityManager.clear();

        User userResp=entityManager.find(User.class,registerResponse.getUserId());

        assertNotNull(userResp);
        assertEquals(Role.ADMIN,userResp.getRole());
        assertEquals("Org",userResp.getOrganisation().getName());
        assertNotEquals("dummy123",userResp.getPasswordHash());
        assertEquals(Currency.getInstance("INR"),userResp.getOrganisation().getCurrency());

    }
}
