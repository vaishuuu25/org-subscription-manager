package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.organisation.OrganisationRepository;
import com.example.subscriptionmanager.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Currency;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TenantIsolationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    UserRepository userRepository;

    @Autowired
    OrganisationRepository organisationRepository;

    private Organisation orgA;
    private Organisation orgB;

    User userInB;

    @BeforeEach
    public void setUp(){
        orgA=new Organisation("Isolation OrgA", Currency.getInstance("INR"));
        organisationRepository.save(orgA);

        orgB=new Organisation("Isolation OrgB", Currency.getInstance("INR"));
        organisationRepository.save(orgB);

        userInB=new User("UserB","tenantb.user@isolation-test.example.com","12345",orgB);
        userRepository.save(userInB);
    }

    @Test
    void changeRole_whenUserBelongsToOtherOrganisation_returns404() throws Exception {
        String token= jwtUtil.generateToken(1L, orgA.getId(), Role.ADMIN);

        String json = """
               {
                    "role":"ADMIN"
               }
               """;

        mockMvc.perform(MockMvcRequestBuilders.patch("/users/"+userInB.getId())
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
        )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void removeUser_whenUserBelongsToOtherOrganisation_returns404() throws Exception {
        String token= jwtUtil.generateToken(1L, orgA.getId(), Role.ADMIN);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/"+userInB.getId())
                        .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));

    }
}
