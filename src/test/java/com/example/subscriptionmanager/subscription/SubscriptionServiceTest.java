package com.example.subscriptionmanager.subscription;

import com.example.subscriptionmanager.exception.ForbiddenException;
import com.example.subscriptionmanager.exception.UserNotFoundException;
import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.organisation.OrganisationRepository;
import com.example.subscriptionmanager.user.Role;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SubscriptionServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    OrganisationRepository organisationRepository;

    @Mock
    SubscriptionRepository subscriptionRepository;

    @InjectMocks
    SubscriptionService subscriptionService;

    private static final Long ORGANISATION_ID = 9L;
    private static final Long CALLER_ID = 5L;
    private static final Long OTHER_USER_ID = 6L;
    private static final Long UNKNOWN_USER_ID=999L;

    Organisation organisation;
    User caller;
    User otherUser;
    User unknownUser;

    @Test
    void createSubscription_whenNoOwnerId_ownerIsTheCaller() {
        CreateSubscriptionRequest subscriptionRequest=validRequest();

        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(CALLER_ID, ORGANISATION_ID))
                .thenReturn(Optional.of(caller));

        when(organisationRepository.findById(ORGANISATION_ID))
                .thenReturn(Optional.of(organisation));

        saveGivesTheEntityAnId();

        SubscriptionResponse subscriptionResponse = subscriptionService.createSubscription(subscriptionRequest,caller.getId(),organisation.getId(),Role.MEMBER);
        ArgumentCaptor<Subscription> captor = ArgumentCaptor.forClass(Subscription.class);
        verify(subscriptionRepository).save(captor.capture());
        assertEquals(caller, captor.getValue().getOwner());
    }

    @Test
    void createSubscription_whenAdminGivesOwnerId_ownerIsThatUser(){
        CreateSubscriptionRequest subscriptionRequest=validRequest();
        subscriptionRequest.setOwnerId(OTHER_USER_ID);

        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(OTHER_USER_ID, ORGANISATION_ID))
                .thenReturn(Optional.of(otherUser));

        when(organisationRepository.findById(ORGANISATION_ID))
                .thenReturn(Optional.of(organisation));

        saveGivesTheEntityAnId();

        SubscriptionResponse subscriptionResponse = subscriptionService.createSubscription(subscriptionRequest,caller.getId(),organisation.getId(),Role.ADMIN);
        ArgumentCaptor<Subscription> captor = ArgumentCaptor.forClass(Subscription.class);
        verify(subscriptionRepository).save(captor.capture());
        assertEquals(otherUser, captor.getValue().getOwner());
    }

    @Test
    void createSubscription_whenMemberGivesOwnerId_throwsForbidden(){
        CreateSubscriptionRequest subscriptionRequest = validRequest();
        subscriptionRequest.setOwnerId(OTHER_USER_ID);

        assertThrows(ForbiddenException.class, () ->
                subscriptionService.createSubscription(subscriptionRequest, caller.getId(), organisation.getId(), Role.MEMBER));

        verifyNoInteractions(userRepository, organisationRepository, subscriptionRepository);
    }

    @Test
    void createSubscription_whenOwnerNotFound_throwsUserNotFound(){
        CreateSubscriptionRequest subscriptionRequest = validRequest();
        subscriptionRequest.setOwnerId(UNKNOWN_USER_ID);

        when(userRepository.findByIdAndOrganisation_IdAndActiveIsTrue(UNKNOWN_USER_ID, ORGANISATION_ID))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                subscriptionService.createSubscription(subscriptionRequest, caller.getId(), organisation.getId(), Role.ADMIN));
        verify(subscriptionRepository, never()).save(any(Subscription.class));
    }

    @Test
    void listSubscriptions_whenSizeIsTooBig_usesTheMaximumSize(){
        int pageNo=0;
        int size=1000;

        when(subscriptionRepository.findByOrganisation_Id(eq(ORGANISATION_ID), any(Pageable.class))).thenReturn(Page.empty());

        PageResponse<SubscriptionResponse> subscriptionResponse=subscriptionService.listSubscriptions(organisation.getId(),pageNo,size);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(subscriptionRepository).findByOrganisation_Id(eq(ORGANISATION_ID),captor.capture());

        assertEquals(50,captor.getValue().getPageSize());
    }

        @Test
        void listSubscriptions_returnsTheRowsAndPageNumbers(){
            Subscription first=new Subscription();
            first.setVendor("Asana");
            first.setOwner(caller);
            first.setRenewalDate(LocalDate.of(2027, 3, 18));
            first.setNoticePeriodDays(30);

            Subscription second=new Subscription();
            second.setVendor("Slack");
            second.setOwner(caller);

            Page<Subscription> page=new PageImpl<>(List.of(first,second), PageRequest.of(1,10), 25);

            when(subscriptionRepository.findByOrganisation_Id(eq(ORGANISATION_ID), any(Pageable.class))).thenReturn(page);

            PageResponse<SubscriptionResponse> result=subscriptionService.listSubscriptions(ORGANISATION_ID,1,10);

            verify(subscriptionRepository).findByOrganisation_Id(eq(ORGANISATION_ID), any(Pageable.class));

            assertEquals(2,result.getContent().size());
            assertEquals("Asana",result.getContent().get(0).getVendor());
            assertEquals(25,result.getTotalElements());
            assertEquals(3,result.getTotalPages());
            assertEquals(LocalDate.of(2027, 2, 16), result.getContent().get(0).getCancelByDate());

        }

    @BeforeEach
    void setUp() {
        organisation = new Organisation("Acme", Currency.getInstance("INR"));
        ReflectionTestUtils.setField(organisation, "id", ORGANISATION_ID);

        caller = new User("Asha", "asha@example.com", "hash", organisation);
        ReflectionTestUtils.setField(caller, "id", CALLER_ID);

        otherUser = new User("Meera", "meera@example.com", "hash", organisation);
        ReflectionTestUtils.setField(otherUser, "id", OTHER_USER_ID);

    }


    private CreateSubscriptionRequest validRequest() {
        CreateSubscriptionRequest request = new CreateSubscriptionRequest();
        request.setVendor("Slack");
        request.setPlanName("Business+");
        request.setCost(new BigDecimal("1250.00"));
        request.setBillingCycle(BillingCycle.MONTHLY);
        request.setStartDate(LocalDate.of(2027, 1, 1));
        request.setRenewalDate(LocalDate.of(2027, 2, 1));
        request.setNoticePeriodDays(30);
        request.setAutoRenew(true);
        return request;
    }

    // a real save() gives a new entity its generated id; the fake does the same
    private void saveGivesTheEntityAnId() {
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription saved = invocation.getArgument(0);
            saved.setId(77L);
            return saved;
        });
    }


}
