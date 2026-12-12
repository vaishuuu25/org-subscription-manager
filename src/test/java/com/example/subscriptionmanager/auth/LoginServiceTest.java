package com.example.subscriptionmanager.auth;
import com.example.subscriptionmanager.exception.InvalidEmailOrPasswordException;
import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.security.JwtUtil;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;



@ExtendWith(MockitoExtension.class)
public class LoginServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    JwtUtil jwtUtil;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    LoginService loginService;

    @Test
    void loginUser_whenCredentialsAreCorrect_returnsToken(){
        String expectedToken="fake-token";
        // arrange

        LoginRequest loginRequest=new LoginRequest();
        loginRequest.setEmail("dummy@gmail.com");
        loginRequest.setPassword("password");


        Organisation organisation=new Organisation("org1",Currency.getInstance("INR"));
        User userRequest=new User("dummy","dummy@gmail.com","password",organisation);

        ReflectionTestUtils.setField(organisation,"id",9L);
        ReflectionTestUtils.setField(userRequest,"id",5L);

        when(userRepository.findByEmailAndActiveIsTrue("dummy@gmail.com")).thenReturn(Optional.of(userRequest));
        when(passwordEncoder.matches(loginRequest.getPassword(),userRequest.getPasswordHash())).thenReturn(true);
        when(jwtUtil.generateToken(userRequest.getId(),userRequest.getOrganisation().getId(),userRequest.getRole())).thenReturn(expectedToken);

        // act

        String token= loginService.loginUser(loginRequest);

        // assert

        assertEquals(expectedToken,token);

    }

    @Test
    void loginUser_whenEmailDoesNotExist_throwsInvalidEmailOrPasswordException(){
        // arrange
        LoginRequest loginRequest=new LoginRequest();
        loginRequest.setEmail("doesnotexists@gmail.com");
        loginRequest.setPassword("dummy");


        when(userRepository.findByEmailAndActiveIsTrue("doesnotexists@gmail.com"))
                .thenReturn(Optional.empty());


        // assert
        assertThrows(InvalidEmailOrPasswordException.class,
                ()->loginService.loginUser(loginRequest));

        verify(passwordEncoder,never()).matches(any(),any());
        verify(jwtUtil,never()).generateToken(any(),any(),any());
    }

    @Test
    void loginUser_whenPasswordIsWrong_throwsInvalidEmailOrPasswordException(){
        // arrange
        LoginRequest loginRequest=new LoginRequest();
        loginRequest.setEmail("dummy@gmail.com");
        loginRequest.setPassword("wrongpassword");

        Organisation organisation=new Organisation("org1",Currency.getInstance("INR"));
        User user=new User("dummy","dummy@gmail.com","password",organisation);

        when(userRepository.findByEmailAndActiveIsTrue("dummy@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())).thenReturn(false);

        assertThrows(InvalidEmailOrPasswordException.class,
                ()->loginService.loginUser(loginRequest));

        verify(jwtUtil,never()).generateToken(any(),any(),any());

    }

    @Test
    void loginUser_whenUserIsInactive_throwsInvalidEmailOrPasswordException(){
        // arrange
        LoginRequest loginRequest=new LoginRequest();
        loginRequest.setEmail("dummy@gmail.com");
        loginRequest.setPassword("password");

        when(userRepository.findByEmailAndActiveIsTrue("dummy@gmail.com")).thenReturn(Optional.empty());

        assertThrows(InvalidEmailOrPasswordException.class,
                ()->loginService.loginUser(loginRequest));

        verify(passwordEncoder,never()).matches(any(),any());
    }
}
