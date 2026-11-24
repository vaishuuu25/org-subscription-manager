package com.example.subscriptionmanager.registration;
import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.user.Role;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import com.example.subscriptionmanager.user.dto.RegisterRequest;
import com.example.subscriptionmanager.user.dto.RegisterResponse;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class RegistrationServiceUnitTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegistrationService registrationService;

    @Test
    void registerOrganisation_whenEmailIsNotTaken_returnsResponseWithAdminRole(){
        //Arrange
        RegisterRequest registerRequest=new RegisterRequest();
        registerRequest.setUserName("dummy");
        registerRequest.setEmail("dummy@gmail.com");
        registerRequest.setPassword("dummy123");
        registerRequest.setOrganisationName("Org");
        registerRequest.setCurrency(Currency.getInstance("INR"));

        //Act
        RegisterResponse registerResponse=registrationService.registerOrganisation(registerRequest);

        // Assert
        assertEquals(Role.ADMIN,registerResponse.getRole());
        assertEquals("dummy@gmail.com",registerResponse.getEmail());
        assertEquals("Org",registerResponse.getOrganisationName());

    }

    @Test
    void registerOrganisation_whenEmailAlreadyExists_throwsEmailAlreadyExistsException(){

        // Arrange
        Organisation organisation=new Organisation("Org1",Currency.getInstance("INR"));
        User user=new User("dummyuser","dummy@gmail.com","dummy123",organisation);

        when(userRepository.findByEmail("dummy@gmail.com")).thenReturn(Optional.of(user));

        //Act
        RegisterRequest registerRequest=new RegisterRequest();
        registerRequest.setUserName("dummy");
        registerRequest.setEmail("dummy@gmail.com");
        registerRequest.setPassword("dummy123");
        registerRequest.setOrganisationName("Org");
        registerRequest.setCurrency(Currency.getInstance("INR"));

        //Assert
        assertThrows(EmailAlreadyExistsException.class,
                ()->registrationService.registerOrganisation(registerRequest));
    }

    @Test
    void registerOrganisation_whenSavingTheUserFails_throwsTheException(){
        // Arrange
        doNothing().when(entityManager).persist( any( Organisation.class));
        doThrow(new RuntimeException("Failed to save user")).when(entityManager).persist( any( User.class));

        RegisterRequest registerRequest=new RegisterRequest();
        registerRequest.setUserName("dummy");
        registerRequest.setEmail("dummy@gmail.com");
        registerRequest.setPassword("dummy123");
        registerRequest.setOrganisationName("Org");
        registerRequest.setCurrency(Currency.getInstance("INR"));

        RuntimeException thrown=assertThrows(RuntimeException.class,
                ()->registrationService.registerOrganisation(registerRequest));

        assertEquals("Failed to save user",thrown.getMessage());

        verify(entityManager).persist(any(Organisation.class));
    }
}
