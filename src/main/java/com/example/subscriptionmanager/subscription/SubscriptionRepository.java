package com.example.subscriptionmanager.subscription;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {
    Optional<Subscription> findByIdAndOrganisation_Id(Long subscriptionId, Long organisationId);
    Page<Subscription> findByOrganisation_Id(Long organisationId, Pageable pageable);
    Page<Subscription>  findByStatusAndOrganisation_Id(SubscriptionStatus status,Long organisationId,Pageable page);
    Page<Subscription> findByOwner_IdAndOrganisation_Id(Long ownerId,Long organisationId,Pageable page);
}
