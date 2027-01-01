package com.example.subscriptionmanager.subscription;

import com.example.subscriptionmanager.exception.ForbiddenException;
import com.example.subscriptionmanager.exception.OrganisationNotFoundException;
import com.example.subscriptionmanager.exception.UserNotFoundException;
import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.organisation.OrganisationRepository;
import com.example.subscriptionmanager.user.Role;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionService {

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final SubscriptionRepository subscriptionRepository;

    private static final int PAGE_DEFAULT_SIZE=10;
    private static final int MAX_SIZE=50;

    public SubscriptionService(UserRepository userRepository,OrganisationRepository organisationRepository,SubscriptionRepository subscriptionRepository){
        this.userRepository=userRepository;
        this.organisationRepository=organisationRepository;
        this.subscriptionRepository=subscriptionRepository;
    }

    @Transactional
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest subscriptionRequest, Long userId,
                                                   Long organisationId, Role role) {

        // 1. Decide which id to look up for the owner
        Long ownerIdToLookUp;

        if (subscriptionRequest.getOwnerId()==null) {                      // no ownerId in the request
            ownerIdToLookUp =userId ;
        } else if (role==Role.MEMBER) {               // ownerId present, caller is a member
            throw new ForbiddenException();
        } else {                        // ownerId present, caller is an admin
            ownerIdToLookUp = subscriptionRequest.getOwnerId();
        }

        // 2. (the lookup of the owner and the organisation)

        Optional<User> userOptional = userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(
                ownerIdToLookUp,
                organisationId);

        if (userOptional.isEmpty()) {
            throw new UserNotFoundException();
        }

        User owner = userOptional.get();

        // 2. Load the Organisation object for organisationId; if it is not found, stop with 404.

        Optional<Organisation> organisationOptional = organisationRepository.findById(organisationId);
        if (organisationOptional.isEmpty()) {
            throw new OrganisationNotFoundException();
        }

        Organisation organisation = organisationOptional.get();

        SubscriptionStatus status;
        if(subscriptionRequest.getTrialEndDate()==null){
            status=SubscriptionStatus.ACTIVE;
        }
        else{
            status=SubscriptionStatus.TRIAL;
        }

        Subscription subscription=new Subscription();
        subscription.setVendor(subscriptionRequest.getVendor());
        subscription.setPlanName(subscriptionRequest.getPlanName());
        subscription.setCost(subscriptionRequest.getCost());
        subscription.setBillingCycle(subscriptionRequest.getBillingCycle());
        subscription.setStartDate(subscriptionRequest.getStartDate());
        subscription.setRenewalDate(subscriptionRequest.getRenewalDate());
        subscription.setNoticePeriodDays(subscriptionRequest.getNoticePeriodDays());
        subscription.setAutoRenew(subscriptionRequest.getAutoRenew());
        subscription.setTrialEndDate(subscriptionRequest.getTrialEndDate());

        subscription.setOwner(owner);
        subscription.setOrganisation(organisation);
        subscription.setStatus(status);

        Subscription savedSubscription=subscriptionRepository.save(subscription);

        SubscriptionResponse subscriptionResponse=SubscriptionResponse.from(savedSubscription);
        return subscriptionResponse;

    }

    @Transactional(readOnly = true)
    public PageResponse<SubscriptionResponse> listSubscriptions(Long organisationId,int pageNo,int size){
        int safePageNo=pageNo,safeSize=size;
        if(safePageNo<0){
            safePageNo=0;
        }
        if(safeSize<1){
            safeSize=PAGE_DEFAULT_SIZE;
        }
        else if(safeSize>MAX_SIZE){
            safeSize=MAX_SIZE;
        }

        Sort sort=Sort.by("vendor").and(Sort.by("id").ascending());
        Pageable pageable= PageRequest.of(safePageNo,safeSize,sort);
        Page<Subscription> subscriptionPage=subscriptionRepository.findByOrganisation_Id(organisationId,pageable);

        List<SubscriptionResponse> subscriptionResponses=new ArrayList<>();
        for(Subscription subscription:subscriptionPage.getContent()){
            subscriptionResponses.add(SubscriptionResponse.from(subscription));
        }
        return new PageResponse<>(subscriptionResponses,safePageNo,safeSize,subscriptionPage.getTotalElements(),subscriptionPage.getTotalPages());
    }

}
