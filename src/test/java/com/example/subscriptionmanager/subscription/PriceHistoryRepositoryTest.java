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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class PriceHistoryRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganisationRepository organisationRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Organisation organisationA;
    private Organisation organisationB;

    private User userA;

    private Subscription slack;
    private Subscription zoom;

    @Test
    void findBySubscriptionAndOrganisation_returnsNewestEffectiveDateFirst(){
        // arrange
        PriceHistory priceHistory1=createPriceHistory(slack,new BigDecimal("12.50"),new BigDecimal("15.00"),
                LocalDate.of(2026,6,1));
        PriceHistory priceHistory2=createPriceHistory(slack,new BigDecimal("10.00"),new BigDecimal("12.50"),
                LocalDate.of(2026,1,15));
        PriceHistory priceHistory3=createPriceHistory(slack,new BigDecimal("15.00"),new BigDecimal("18.00"),
                LocalDate.of(2026,11,1));

        // reload
        entityManager.flush();
        entityManager.clear();

        // act
        Page<PriceHistory> page=priceHistoryRepository.findBySubscription_IdAndSubscription_Organisation_IdOrderByEffectiveDateDesc(slack.getId(),
                organisationA.getId(), PageRequest.of(0,10));


        assertEquals(3,page.getTotalElements());
        assertEquals(priceHistory3.getEffectiveDate(),page.getContent().get(0).getEffectiveDate());
        assertEquals(priceHistory1.getEffectiveDate(),page.getContent().get(1).getEffectiveDate());
        assertEquals(priceHistory2.getEffectiveDate(),page.getContent().get(2).getEffectiveDate());
    }

    @Test
    void findBySubscriptionAndOtherOrganisation_returnsEmpty(){
        PriceHistory priceHistory1=createPriceHistory(slack,new BigDecimal("12.50"),new BigDecimal("15.00"),
                LocalDate.of(2026,6,1));

        entityManager.flush();
        entityManager.clear();

        Page<PriceHistory> page=priceHistoryRepository.findBySubscription_IdAndSubscription_Organisation_IdOrderByEffectiveDateDesc(slack.getId(),
                organisationB.getId(), PageRequest.of(0,10));

        assertTrue(page.getContent().isEmpty());

    }

    @Test
    void findBySubscription_returnsOnlyThatSubscriptionsChanges(){
        // arrange
        createPriceHistory(slack,new BigDecimal("12.50"),new BigDecimal("15.00"),
                LocalDate.of(2026,6,1));
        createPriceHistory(zoom,new BigDecimal("10.00"),new BigDecimal("12.50"),
                LocalDate.of(2026,1,15));

        entityManager.flush();
        entityManager.clear();

        Page<PriceHistory> page=priceHistoryRepository.findBySubscription_IdAndSubscription_Organisation_IdOrderByEffectiveDateDesc(slack.getId(),
                organisationA.getId(), PageRequest.of(0,10));

        assertEquals(1,page.getTotalElements());
        for(PriceHistory priceHistory:page.getContent()){
            assertEquals(slack.getId(),priceHistory.getSubscription().getId());
        }
    }

    @BeforeEach
    void setUp() {
        organisationA = organisationRepository.save(new Organisation("Acme Corp", Currency.getInstance("INR")));
        organisationB = organisationRepository.save(new Organisation("Globex Ltd", Currency.getInstance("USD")));
        userA = userRepository.save(new User("Asha Rao", "asha@acme.test", "hashed-password-1", organisationA));
        slack = createSubscription(userA, organisationA, SubscriptionStatus.ACTIVE, "Slack");
        zoom = createSubscription(userA, organisationA, SubscriptionStatus.ACTIVE, "Zoom");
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

    private PriceHistory createPriceHistory(Subscription subscription,BigDecimal oldCost,BigDecimal newCost,
                                            LocalDate effectiveDate){
        PriceHistory priceHistory=new PriceHistory(subscription,oldCost,newCost,effectiveDate);
        return  priceHistoryRepository.save(priceHistory);
    }
}
