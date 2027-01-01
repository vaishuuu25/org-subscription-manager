package com.example.subscriptionmanager.subscription;

import com.example.subscriptionmanager.security.AuthenticatedUser;
import com.example.subscriptionmanager.security.CurrentUser;
import com.example.subscriptionmanager.user.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/subscriptions")
    public ResponseEntity<PageResponse<SubscriptionResponse>> getSubscriptions(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10" ) int size){
        AuthenticatedUser currentUser=CurrentUser.get();
        Long organisationId= currentUser.getOrganisationId();
        PageResponse<SubscriptionResponse> subscriptionPageResponse=subscriptionService.listSubscriptions(organisationId,page,size);
        return ResponseEntity.status(HttpStatus.OK).body(subscriptionPageResponse);
    }
}
