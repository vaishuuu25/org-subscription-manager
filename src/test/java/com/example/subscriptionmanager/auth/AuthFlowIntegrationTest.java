package com.example.subscriptionmanager.auth;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthFlowIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void registerThenLogin_returnsTokenForTheNewAdmin() throws Exception {

        // register

        String json = """
                {
                   "userName": "Flow Admin",
                   "email": "flow.admin@flow-test.example.com",
                   "password": "Welcome123",
                   "organisationName": "Flow Test Org",
                   "currency": "INR"
                 }
               """;

        mockMvc.perform(MockMvcRequestBuilders.post("/register")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("flow.admin@flow-test.example.com"));

        //login

        json = """
                {
                     "email": "flow.admin@flow-test.example.com",
                     "password": "Welcome123"
                   }
               """;

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());


    }

    @Test
    void loginThenCurrentUser_returnsTheSameUser() throws Exception {

        String token= registerAndLoginAdmin();

        // get users

        mockMvc.perform(MockMvcRequestBuilders.get("/me")
                        .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").isNotEmpty())
                .andExpect(jsonPath("$.organisationId").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void adminCreatesUser_thenNewUserCanLogin() throws Exception {
        String token= registerAndLoginAdmin();

        // admin registers user

        String json= """
                {
                  "name": "Flow Member",
                  "email": "flow.member@flow-test.example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("flow.member@flow-test.example.com"));

        // new user login

        json= """
                {
                  "email": "flow.member@flow-test.example.com",
                  "password": "Welcome123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void registerTwiceWithSameEmail_returns409WithErrorBody() throws Exception {
        registerAndLoginAdmin();

        String registerJson = """
            {
               "userName": "Flow Admin",
               "email": "flow.admin@flow-test.example.com",
               "password": "Welcome123",
               "organisationName": "Flow Test Org",
               "currency": "INR"
             }
            """;
        mockMvc.perform(MockMvcRequestBuilders.post("/register")
                        .content(registerJson)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("User with email flow.admin@flow-test.example.com already exists."));

    }

    @Test
    void removedUserTriesToLogin_isRejected() throws Exception {
        // admin registers and logs in
        String token=registerAndLoginAdmin();

        // admin registers a user
        String json= """
                {
                  "name": "Flow Member",
                  "email": "flow.member@flow-test.example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;
        MvcResult loginResult=mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isCreated())
                .andReturn();

        String content=loginResult.getResponse().getContentAsString();
        Integer userId=JsonPath.read(content,"$.id");

        // admin deletes the user

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/"+userId)
                .header("Authorization","Bearer "+token))
                .andExpect(status().isNoContent());

        // deleted user logs in

        json= """
                {
                  "email": "flow.member@flow-test.example.com",
                  "password": "Welcome123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

    }

    @Test
    void loginWithUnknownEmail_isRejected() throws Exception {
        // login
        String json= """
                {
                  "email": "nobody@flow-test.example.com",
                  "password": "Welcome123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

    }

    private String registerAndLoginAdmin() throws Exception {
        String registerJson = """
            {
               "userName": "Flow Admin",
               "email": "flow.admin@flow-test.example.com",
               "password": "Welcome123",
               "organisationName": "Flow Test Org",
               "currency": "INR"
             }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/register")
                        .content(registerJson)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        String loginJson = """
            {
               "email": "flow.admin@flow-test.example.com",
               "password": "Welcome123"
             }
            """;

        MvcResult loginResult = mockMvc.perform(MockMvcRequestBuilders.post("/login")
                        .content(loginJson)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(loginResult.getResponse().getContentAsString(), "$.token");
    }

}
