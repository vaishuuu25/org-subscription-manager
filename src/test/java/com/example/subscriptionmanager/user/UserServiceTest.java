package com.example.subscriptionmanager.user;


import com.example.subscriptionmanager.exception.EmailAlreadyExistsException;
import com.example.subscriptionmanager.exception.LastAdminException;
import com.example.subscriptionmanager.exception.OrganisationNotFoundException;
import com.example.subscriptionmanager.exception.UserNotFoundException;
import com.example.subscriptionmanager.organisation.Organisation;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    EntityManager entityManager;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    UserRepository userRepository;

    @Mock
    User user;

    @Mock
    Organisation organisation;

    @InjectMocks
    UserService userService;

    @Test
    void createUser_whenEmailIsNew_savesUserAndReturnsResponse(){
        // arrange the request
        CreateUserRequest userRequest=new CreateUserRequest();
        userRequest.setName("Test Member");
        userRequest.setEmail("member2@example.com");
        userRequest.setTemporaryPassword("Welcome123");

        // stubs
        when(userRepository.findByEmail(userRequest.getEmail())).thenReturn(Optional.empty());
        when(entityManager.find(Organisation.class,1L)).thenReturn(organisation);
        when(passwordEncoder.encode("Welcome123")).thenReturn("hash-pw");

        // act
        CreateUserResponse response = userService.createUser(userRequest, 1L);

        // assert
        assertEquals("Test Member",response.getName());
        assertEquals("member2@example.com",response.getEmail());
        assertEquals(Role.MEMBER,response.getRole());
        assertEquals(1L,response.getOrganisationId());

        verify(entityManager).persist(any());
    }

    @Test
    void createUser_whenEmailAlreadyExists_throwsEmailAlreadyExistsException(){
        // arrange the request
        CreateUserRequest userRequest=new CreateUserRequest();
        userRequest.setName("Test Member");
        userRequest.setEmail("member2@example.com");
        userRequest.setTemporaryPassword("Welcome123");

        // arrange the mock
        when(userRepository.findByEmail(userRequest.getEmail())).thenReturn(Optional.of(user));

        // assert and check
        assertThrows(EmailAlreadyExistsException.class,()->userService.createUser(userRequest,1L));
        verify(entityManager,never()).persist(any());
    }

    @Test
    void createUser_whenOrganisationNotFound_throwsOrganisationNotFoundException(){
        // arrange the request
        CreateUserRequest userRequest=new CreateUserRequest();
        userRequest.setName("Test Member");
        userRequest.setEmail("member2@example.com");
        userRequest.setTemporaryPassword("Welcome123");

        // arrange the mock
        when(userRepository.findByEmail(userRequest.getEmail())).thenReturn(Optional.empty());

        // arrange the mock
        when(entityManager.find(Organisation.class,1L)).thenReturn(null);

        // assert and check
        assertThrows(OrganisationNotFoundException.class,()->userService.createUser(userRequest,1L));
        verify(entityManager,never()).persist(any());
    }

    @Test
    void createUser_savesHashedPassword_notPlainText(){
        // arrange the request
        CreateUserRequest userRequest=new CreateUserRequest();
        userRequest.setName("Test Member");
        userRequest.setEmail("member2@example.com");
        userRequest.setTemporaryPassword("Welcome123");

        // stubs
        when(userRepository.findByEmail(userRequest.getEmail())).thenReturn(Optional.empty());
        when(entityManager.find(Organisation.class,1L)).thenReturn(organisation);
        when(passwordEncoder.encode("Welcome123")).thenReturn("hash-pw");

        // act
        CreateUserResponse response = userService.createUser(userRequest, 1L);

        // capture
        ArgumentCaptor<User> captor=ArgumentCaptor.forClass(User.class);
        verify(entityManager).persist(captor.capture());

        User savedUser=captor.getValue();

        // assert
        assertEquals("hash-pw",savedUser.getPasswordHash());
        assertNotEquals("Welcome123",savedUser.getPasswordHash());

    }

    @Test
    void changeRole_whenUserNotInOrganisation_throwsUserNotFoundException(){
        // arrange the request
        ChangeRoleRequest roleRequest=new ChangeRoleRequest();
        roleRequest.setRole(Role.ADMIN);

        // stub
        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(5L,9L)).thenReturn(Optional.empty());

        // assert

        assertThrows(UserNotFoundException.class,
                ()-> userService.changeRole(5L,9L,roleRequest)
        );
    }

    @Test
    void changeRole_whenUserInOrganisation_changesRole(){
        // arrange the request
        ChangeRoleRequest roleRequest=new ChangeRoleRequest();
        roleRequest.setRole(Role.ADMIN);

        // stub
        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(5L,9L)).thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(5L);
        when(user.getName()).thenReturn("Test Member");
        when(user.getEmail()).thenReturn("member2@example.com");
        when(user.getRole()).thenReturn(Role.ADMIN);
        when(user.getOrganisation()).thenReturn(organisation);
        when(organisation.getId()).thenReturn(9L);

        UserResponse userResponse=userService.changeRole(5L,9L,roleRequest);

        verify(user).changeRole(Role.ADMIN);

        assertEquals(5L,userResponse.getId());
        assertEquals("Test Member",userResponse.getName());
        assertEquals("member2@example.com",userResponse.getEmail());
        assertEquals(Role.ADMIN,userResponse.getRole());
        assertEquals(9L,userResponse.getOrganisationId());
    }


    @Test
    void removeUser_whenLastActiveAdmin_throwsLastAdminException() {
        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(5L, 9L)).thenReturn(Optional.of(user));
        when(user.isActive()).thenReturn(true);
        when(user.getRole()).thenReturn(Role.ADMIN);
        when(user.getOrganisation()).thenReturn(organisation);
        when(organisation.getId()).thenReturn(9L);
        when(userRepository.countByOrganisation_IdAndRoleAndActiveIsTrue(9L, Role.ADMIN)).thenReturn(1L);

        assertThrows(LastAdminException.class, () -> userService.removeUser(5L, 9L));

        verify(user, never()).deactivate();
    }

    @Test
    void changeRole_whenDemotingLastActiveAdmin_throwsLastAdminException() {
        ChangeRoleRequest roleRequest = new ChangeRoleRequest();
        roleRequest.setRole(Role.MEMBER);

        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(5L, 9L)).thenReturn(Optional.of(user));
        when(user.isActive()).thenReturn(true);
        when(user.getRole()).thenReturn(Role.ADMIN);
        when(user.getOrganisation()).thenReturn(organisation);
        when(organisation.getId()).thenReturn(9L);
        when(userRepository.countByOrganisation_IdAndRoleAndActiveIsTrue(9L, Role.ADMIN)).thenReturn(1L);

        assertThrows(LastAdminException.class, () -> userService.changeRole(5L, 9L, roleRequest));

        verify(user, never()).changeRole(any(Role.class));
    }

    @Test
    void removeUser_whenAnotherAdminExists_marksUserInactive() {
        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(5L, 9L)).thenReturn(Optional.of(user));
        when(user.isActive()).thenReturn(true);
        when(user.getRole()).thenReturn(Role.ADMIN);
        when(user.getOrganisation()).thenReturn(organisation);
        when(organisation.getId()).thenReturn(9L);
        when(userRepository.countByOrganisation_IdAndRoleAndActiveIsTrue(9L, Role.ADMIN)).thenReturn(2L);

        userService.removeUser(5L, 9L);

        verify(user).deactivate();
    }
}
