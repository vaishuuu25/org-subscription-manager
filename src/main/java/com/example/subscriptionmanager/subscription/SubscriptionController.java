package com.example.subscriptionmanager.subscription;


import com.example.subscriptionmanager.security.AuthenticatedUser;
import com.example.subscriptionmanager.security.CurrentUser;
import com.example.subscriptionmanager.user.Role;
import com.example.subscriptionmanager.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.http.HttpResponse;

@RestController
@RequestMapping()
public class SubscriptionController {

    private SubscriptionService subscriptionService;
    public SubscriptionController(SubscriptionService subscriptionService){
        this.subscriptionService=subscriptionService;
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<SubscriptionResponse> postSubscriptions(@Valid @RequestBody CreateSubscriptionRequest subscriptionRequest){
        AuthenticatedUser currentUser=CurrentUser.get();
        Long userId= currentUser.getUserId();
        Long organisationId=currentUser.getOrganisationId();
        Role role=currentUser.getRole();
        SubscriptionResponse subscriptionResponse=subscriptionService.createSubscription(subscriptionRequest,userId,organisationId,role);
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionResponse);
    }
}
