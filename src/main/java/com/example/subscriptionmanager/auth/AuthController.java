package com.example.subscriptionmanager.auth;

import com.example.subscriptionmanager.registration.RegistrationService;
import com.example.subscriptionmanager.security.AuthenticatedUser;
import com.example.subscriptionmanager.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;

    public AuthController(RegistrationService registrationService,LoginService loginService){
        this.registrationService=registrationService;
        this.loginService=loginService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody @Valid RegisterRequest registerRequest){
        RegisterResponse registerResponse=registrationService.registerOrganisation(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(registerResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest loginRequest){
        String token=loginService.loginUser(loginRequest);
        LoginResponse loginResponse=new LoginResponse(token);
        return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(){
        AuthenticatedUser principal= CurrentUser.get();
        CurrentUserResponse currentUserResponse=new CurrentUserResponse(principal.getUserId(), principal.getOrganisationId(),principal.getRole() );
        return ResponseEntity.status(HttpStatus.OK).body(currentUserResponse);
    }
}
