package com.example.subscriptionmanager.subscription;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory,Long> {
    Page<PriceHistory> findBySubscription_IdAndSubscription_Organisation_IdOrderByEffectiveDateDesc(Long subscriptionId, Long organisationId,
                                                                            Pageable pageable);

}
