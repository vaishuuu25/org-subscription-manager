package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService=userService;
    }

    @PostMapping("/users")
    public ResponseEntity<CreateUserResponse> createUser(@RequestBody @Valid CreateUserRequest userRequest){
        Long organisationId=CurrentUser.get().getOrganisationId();
        CreateUserResponse userResponse=userService.createUser(userRequest,organisationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

}
