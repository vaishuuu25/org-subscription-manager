package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.exception.LastAdminException;
import com.example.subscriptionmanager.exception.UserNotFoundException;
import com.example.subscriptionmanager.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtUtil jwtUtil;

    @MockitoBean
    UserService userService;

    @Test
    void createUser_whenBodyIsInvalid_returns400AndServiceNotCalled() throws Exception {
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json= """
               {
                   "name":"",
                   "email":"hello",
                   "temporaryPassword":"abc"
               }
               """;

        // act
        mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token))
                // assert
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_whenBodyIsValid_returns201AndUserDetails() throws Exception {
        // arrange
        String token = jwtUtil.generateToken(1L, 9L, Role.ADMIN);
        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;
        CreateUserResponse userResponse = new CreateUserResponse(10L, "Test Member",
                "member2@example.com", Role.MEMBER, 9L);
        when(userService.createUser(any(CreateUserRequest.class), eq(9L))).thenReturn(userResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token))
                // assert
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.email").value("member2@example.com"))
                .andExpect(jsonPath("$.name").value("Test Member"))
                .andExpect(jsonPath("$.role").value("MEMBER"))
                .andExpect(jsonPath("$.organisationId").value(9));
    }

    @Test
    void createUser_whenEmailAlreadyExists_returns409() throws Exception {
        // arrange
        String token = jwtUtil.generateToken(1L, 9L, Role.ADMIN);
        String message = "User with email member2@example.com already exists.";
        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;

        when(userService.createUser(any(CreateUserRequest.class),eq(9L))).thenThrow(new EmailAlreadyExistsException(message));
        // act
        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .header("Authorization", "Bearer " + token)
                )
                // assert
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(message));
    }

    @Test
    void createUser_whenCallerIsMember_returns403AndServiceNotCalled() throws Exception {
        // arrange
        String token = jwtUtil.generateToken(1L, 9L, Role.MEMBER);
        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+ token)
                )
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void changeRole_whenCallerIsMember_returns403AndServiceNotCalled() throws Exception {
        // arrange
        String token= jwtUtil.generateToken(1L,9L,Role.MEMBER);

        String json = """
               {
                  "role":"ADMIN"
               }
               """;

        mockMvc.perform(MockMvcRequestBuilders.patch("/users/5")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
                )
        .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void changeRole_whenCallerIsAdmin_returns200AndUpdatedUser() throws Exception {
        // arrange
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json = """
               {
                  "role":"ADMIN"
               }
               """;


        UserResponse userResponse = new UserResponse(5L, "Test Member",
                "member2@example.com", Role.ADMIN, 9L);

        when(userService.changeRole(eq(5L),eq(9L),any(ChangeRoleRequest.class))).thenReturn(userResponse);

        mockMvc.perform(MockMvcRequestBuilders.patch("/users/5")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.email").value("member2@example.com"))
                .andExpect(jsonPath("$.name").value("Test Member"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.organisationId").value(9));

    }

    @Test
    void removeUser_whenCallerIsMember_returns403AndServiceNotCalled() throws Exception {
        String token = jwtUtil.generateToken(1L, 9L, Role.MEMBER);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/5")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }


    @Test
    void removeUser_whenCallerIsAdmin_returns204AndCallsServiceWithOrganisationFromToken() throws Exception {
        String token = jwtUtil.generateToken(1L, 9L, Role.ADMIN);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/5")
                .header("Authorization","Bearer "+token))
                .andExpect(status().isNoContent());

        verify(userService).removeUser(5L,9L);
    }

    @Test
    void removeUser_whenUserNotFound_returns404() throws Exception {
        String token=jwtUtil.generateToken(1L,9L,Role.ADMIN);

        doThrow(new UserNotFoundException()).when(userService).removeUser(5L,9L);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/5")
                .header("Authorization","Bearer "+token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));

    }

    @Test
    void removeUser_whenNoToken_returns401AndServiceNotCalled() throws Exception {
            mockMvc.perform(
                            MockMvcRequestBuilders.delete("/users/5")
                    )
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(userService);
    }

    @Test
    void changeRole_whenUserNotFound_returns404() throws Exception {
        // arrange
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json = """
               {
                  "role":"ADMIN"
               }
               """;


        when(userService.changeRole(eq(5L),eq(9L),any(ChangeRoleRequest.class))).thenThrow(new UserNotFoundException());

        mockMvc.perform(MockMvcRequestBuilders.patch("/users/5")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));

    }

    @Test
    void removeUser_whenLastAdmin_returns409() throws Exception {
        String token=jwtUtil.generateToken(1L,9L, Role.ADMIN);

        doThrow(new LastAdminException()).when(userService).removeUser(1L,9L);

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/1")
                .header("Authorization","Bearer "+token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The last admin of an organisation cannot be removed or demoted"));
    }

    @Test
    void changeRole_whenLastAdmin_returns409() throws Exception {
        // arrange
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json = """
               {
                  "role":"MEMBER"
               }
               """;

        when(userService.changeRole(eq(1L),eq(9L),any(ChangeRoleRequest.class))).thenThrow(new LastAdminException());

        mockMvc.perform(MockMvcRequestBuilders.patch("/users/1")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The last admin of an organisation cannot be removed or demoted"));
    }

    @Test
    void changeRole_whenRoleMissing_returns400() throws Exception {
        // arrange
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json = """
               {
               
               }
               """;
        mockMvc.perform(
                        MockMvcRequestBuilders.patch("/users/5")
                                .content(json)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation Failed"));

        verifyNoInteractions(userService);
    }

    @Test
    void changeRole_whenRoleIsInvalid_returns400() throws Exception {
        // arrange
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json = """
               {
                    "role":"BOSS"
               }
               """;

        mockMvc.perform(
                        MockMvcRequestBuilders.patch("/users/5")
                                .content(json)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization","Bearer "+token)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_whenUnexpectedErrorOccurs_returns500() throws Exception {
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;

        when(userService.createUser(any(CreateUserRequest.class),eq(9L))).thenThrow(new RuntimeException("could not connect to database at 10.0.0.5"));
        mockMvc.perform(
                        MockMvcRequestBuilders.post("/users")
                                .content(json)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization","Bearer "+ token)
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again later."));
    }

    @Test
    void createUser_whenNoToken_returns401WithErrorBody() throws Exception {
        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;
        mockMvc.perform(
                MockMvcRequestBuilders.post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)

        )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication required"));
    }

    @Test
    void createUser_whenTokenIsInvalid_returns401WithErrorBody() throws Exception {
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);
        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;
        mockMvc.perform(
                        MockMvcRequestBuilders.post("/users")
                                .content(json)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization","Bearer not-a-real-token")

                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication required"));
    }

    @Test
    void createUser_whenCallerIsMember_returns403WithErrorBody() throws Exception {
        String token= jwtUtil.generateToken(1L,9L,Role.MEMBER);

        String json = """
                {
                  "name": "Test Member",
                  "email": "member2@example.com",
                  "temporaryPassword": "Welcome123"
                }
                """;
        mockMvc.perform(
                        MockMvcRequestBuilders.post("/users")
                                .content(json)
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization","Bearer "+token)

                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access denied"));

    }

    @Test
    void unknownUrl_whenAuthenticated_returns404WithErrorBody() throws Exception {
        String token= jwtUtil.generateToken(1L,9L,Role.ADMIN);

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/no-such-page")
                                .header("Authorization","Bearer "+token)

                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Resource not found"));
    }
}
