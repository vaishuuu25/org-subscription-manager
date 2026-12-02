package com.example.subscriptionmanager.auth;

import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.registration.RegistrationService;
import com.example.subscriptionmanager.user.Role;
import com.example.subscriptionmanager.user.dto.RegisterRequest;
import com.example.subscriptionmanager.user.dto.RegisterResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Currency;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RegistrationService registrationService;

    @Test
    void register_whenValidRequest_returns201AndResponseBody() throws Exception {
        // arrange
        RegisterResponse registerResponse=new RegisterResponse(1L,"dummy","dummy@gmail.com",
                Role.ADMIN,101L,"Org1", Currency.getInstance("INR"));
        when(registrationService.registerOrganisation( any(RegisterRequest.class))).thenReturn(registerResponse);


        String json= """
                {
                    "userName":	"dummy",
                    "email":"dummy@gmail.com",
                    "password":"password123",
                    "organisationName":"Org1",
                    "currency":"INR"
                }
                """;


        // act
        mockMvc.perform(
                post("/register")
                    .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                )
                // assert
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("dummy@gmail.com"));
    }

    @Test
    void register_whenEmailAlreadyExists_returns409() throws Exception {
        // arrange

        RegisterResponse registerResponse=new RegisterResponse(1L,"dummy","dummy@gmail.com",
                Role.ADMIN,101L,"Org1", Currency.getInstance("INR"));
        when(registrationService.registerOrganisation(any(RegisterRequest.class))).thenThrow(
                new EmailAlreadyExistsException("User with email "+registerResponse.getEmail()+" already exists.")
        );

        String json= """
                {
                    "userName":	"dummy",
                    "email":"dummy@gmail.com",
                    "password":"password123",
                    "organisationName":"Org1",
                    "currency":"INR"
                }
                """;
        // act
        mockMvc.perform(
                        post("/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                // assert
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User with email "+registerResponse.getEmail()+" already exists."));
    }

    @Test
    void register_whenRequestIsInvalid_returns400() throws Exception {
        String json= """
                {
                    "userName":"",
                    "email":"dummy@gmail.com",
                    "password":"password123",
                    "organisationName":"Org1",
                    "currency":"INR"
                }
                """;

        mockMvc.perform(
                        post("/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                // assert
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation Failed"));
                verify(registrationService,never()).registerOrganisation(any(RegisterRequest.class));
    }
}
