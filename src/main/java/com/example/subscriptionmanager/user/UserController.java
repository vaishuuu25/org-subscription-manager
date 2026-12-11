package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PatchMapping("/users/{id}")
    public ResponseEntity<UserResponse> changeRole(@PathVariable Long id,
                                                   @RequestBody @Valid ChangeRoleRequest roleRequest){

        Long organisationId=CurrentUser.get().getOrganisationId();
        UserResponse userResponse=userService.changeRole(id,organisationId,roleRequest);

        return ResponseEntity.status(HttpStatus.OK).body(userResponse);

    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id){

        Long organisationId=CurrentUser.get().getOrganisationId();
        userService.removeUser(id,organisationId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
