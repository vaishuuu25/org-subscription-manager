package com.example.subscriptionmanager.auth;

import com.example.subscriptionmanager.security.JwtUtil;
import com.example.subscriptionmanager.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest()
@AutoConfigureMockMvc
public class CurrentUserEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtUtil jwtUtil;

    @Test
    void currentUser_whenTokenIsValid_returns200AndCallerDetails() throws Exception {
        // arrange
        String token=jwtUtil.generateToken(5L,9L, Role.ADMIN);

        // act
        mockMvc.perform(MockMvcRequestBuilders.get("/me")
                        .header("Authorization","Bearer "+token))
        // assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(5))
                .andExpect(jsonPath("$.organisationId").value(9))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void currentUser_whenNoToken_returns401() throws Exception {
        // act
        mockMvc.perform(MockMvcRequestBuilders.get("/me"))
                // assert
                .andExpect(status().isUnauthorized());
    }

    @Test
    void currentUser_whenTokenIsFake_returns401() throws Exception {
        // arrange
        String token="this-is-not-a-real-token";

        // act
        mockMvc.perform(MockMvcRequestBuilders.get("/me")
                        .header("Authorization","Bearer "+token))
                // assert
                .andExpect(status().isUnauthorized());
    }
}
