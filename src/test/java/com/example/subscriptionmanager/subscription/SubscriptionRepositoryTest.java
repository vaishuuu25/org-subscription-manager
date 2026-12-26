package com.example.subscriptionmanager.subscription;

import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.organisation.OrganisationRepository;
import com.example.subscriptionmanager.user.User;
import com.example.subscriptionmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class SubscriptionRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganisationRepository organisationRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Organisation organisationA;
    private Organisation organisationB;
    private User userA;
    private User userB;

    @Test
    void findByIdAndOrganisationId_whenSameOrganisation_returnsSubscription(){
        Subscription newSubscription=createSubscription(userA,organisationA,SubscriptionStatus.ACTIVE,"Slack");

        entityManager.flush();
        entityManager.clear();

        Optional<Subscription> subscription=subscriptionRepository.findByIdAndOrganisation_Id(newSubscription.getId(), organisationA.getId());

        assertTrue(subscription.isPresent());
        assertEquals("Slack",subscription.get().getVendor());
        assertEquals(new BigDecimal("12.50"),subscription.get().getCost());
    }

    @Test
    void findByIdAndOrganisationId_whenOtherOrganisation_returnsEmpty(){
        Subscription newSubscription=createSubscription(userA,organisationA,SubscriptionStatus.ACTIVE,"Slack");

        Optional<Subscription> subscription=subscriptionRepository.findByIdAndOrganisation_Id(newSubscription.getId(), organisationB.getId());

        assertTrue(subscription.isEmpty());
    }

    @Test
    void findByOrganisationId_returnsOnlyThatOrganisationsSubscriptions(){
        Subscription subscriptionA=createSubscription(userA,organisationA,SubscriptionStatus.ACTIVE,"Slack");
        Subscription subscriptionB=createSubscription(userA,organisationA,SubscriptionStatus.ACTIVE,"Zoom");
        Subscription subscriptionC=createSubscription(userB,organisationB,SubscriptionStatus.ACTIVE,"Figma");

        entityManager.flush();
        entityManager.clear();

        Page<Subscription> page=subscriptionRepository.findByOrganisation_Id(organisationA.getId(), PageRequest.of(0,10));

        assertEquals(2,page.getTotalElements());
        assertEquals(2,page.getContent().size());

        List<String> vendors=new ArrayList<>();
        for(Subscription s:page.getContent()){
            vendors.add(s.getVendor());
        }

        assertTrue(vendors.contains("Slack"));
        assertTrue(vendors.contains("Zoom"));
        assertFalse(vendors.contains("Figma"));
    }

    @Test
    void findByStatusAndOrganisationId_filtersByStatus(){
        Subscription subscriptionA=createSubscription(userA,organisationA,SubscriptionStatus.ACTIVE,"Slack");
        Subscription subscriptionB=createSubscription(userA,organisationA,SubscriptionStatus.CANCELLED,"Zoom");
        Subscription subscriptionC=createSubscription(userB,organisationB,SubscriptionStatus.ACTIVE,"Figma");

        entityManager.flush();
        entityManager.clear();

        Page<Subscription> page= subscriptionRepository.findByStatusAndOrganisation_Id(SubscriptionStatus.ACTIVE,organisationA.getId(),PageRequest.of(0,10));

        assertEquals(1,page.getTotalElements());
        assertEquals(1,page.getContent().size());

        List<String> vendors=new ArrayList<>();
        for(Subscription subscription:page.getContent()){
            vendors.add(subscription.getVendor());
        }

        assertTrue(vendors.contains("Slack"));

        Subscription result=page.getContent().get(0);
        assertEquals(SubscriptionStatus.ACTIVE,result.getStatus());

    }

    @Test
    void findByOwnerIdAndOrganisationId_filtersByOwner(){
        Subscription subscriptionA=createSubscription(userA,organisationA,SubscriptionStatus.ACTIVE,"Slack");
        Subscription subscriptionB=createSubscription(userB,organisationA,SubscriptionStatus.CANCELLED,"Zoom");
        Subscription subscriptionC=createSubscription(userA,organisationB,SubscriptionStatus.ACTIVE,"Figma");

        entityManager.flush();
        entityManager.clear();

        Page<Subscription> page=subscriptionRepository.findByOwner_IdAndOrganisation_Id(userA.getId(),organisationA.getId(),PageRequest.of(0,10));

        assertEquals(1,page.getTotalElements());
        assertEquals(1,page.getContent().size());

        List<String> vendors=new ArrayList<>();
        for(Subscription s:page.getContent()){
            vendors.add(s.getVendor());
        }

        assertTrue(vendors.contains("Slack"));
        assertFalse(vendors.contains("Zoom"));
        assertFalse(vendors.contains("Figma"));

    }

    @BeforeEach
    void setUp() {
        organisationA = organisationRepository.save(new Organisation("Acme Corp", Currency.getInstance("INR")));
        organisationB = organisationRepository.save(new Organisation("Globex Ltd", Currency.getInstance("USD")));
        userA = userRepository.save(new User("Asha Rao", "asha@acme.test", "hashed-password-1", organisationA));
        userB = userRepository.save(new User("Ravi Kumar", "ravi@acme.test", "hashed-password-2", organisationA));
    }

    private Subscription createSubscription(User owner, Organisation organisation,SubscriptionStatus status
                                            ,String vendor ){
        Subscription subscription = new Subscription();
        subscription.setVendor(vendor);
        subscription.setPlanName("Business Plus");
        subscription.setCost(new BigDecimal("12.50"));
        subscription.setBillingCycle(BillingCycle.MONTHLY);
        subscription.setStartDate(LocalDate.of(2026, 1, 15));
        subscription.setRenewalDate(LocalDate.of(2027, 1, 15));
        subscription.setNoticePeriodDays(30);
        subscription.setAutoRenew(true);
        subscription.setOwner(owner);
        subscription.setOrganisation(organisation);
        subscription.setStatus(status);

        subscriptionRepository.save(subscription);
        return subscription;
    }
}
