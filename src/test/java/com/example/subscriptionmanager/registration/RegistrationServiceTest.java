package com.example.subscriptionmanager.registration;

import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.security.PasswordConfig;
import com.example.subscriptionmanager.security.SecurityConfig;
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
import org.springframework.security.crypto.password.PasswordEncoder;


import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({RegistrationService.class, PasswordConfig.class})
public class RegistrationServiceTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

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

    @Test
    public void registerOrganisation_whenEmailAlreadyExists_throwsEmailAlreadyExistsException() {
        // arrange: an existing user with the "taken" email
        Organisation organisation = new Organisation("Existing Org", Currency.getInstance("INR"));
        entityManager.persist(organisation);
        User existingUser = new User("Existing User", "dummy@gmail.com", "some-hash", organisation);
        entityManager.persist(existingUser);

        // the request uses the same email
        RegisterRequest request = new RegisterRequest();
        request.setUserName("New User");
        request.setEmail("dummy@gmail.com");
        request.setPassword("password123");
        request.setOrganisationName("New Org");
        request.setCurrency(Currency.getInstance("INR"));

        // act and assert
        EmailAlreadyExistsException exception = assertThrows(EmailAlreadyExistsException.class,
                () -> registrationService.registerOrganisation(request));
        assertTrue(exception.getMessage().contains("dummy@gmail.com"));
    }

    @Test
    void registerOrganisation_whenRequestIsValid_storesBcryptHashOfThePassword(){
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
        assertTrue(userResp.getPasswordHash().startsWith("$2a$10$"));

        assertEquals(60,userResp.getPasswordHash().length());

        assertTrue(passwordEncoder.matches("dummy123", userResp.getPasswordHash()));
        assertFalse(passwordEncoder.matches("dummy", userResp.getPasswordHash()));


    }
}
