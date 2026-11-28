package com.health.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.health.model.entity.SubscriptionTrial;
import java.util.Optional;

@Repository
public interface SubscriptionTrialRepository extends JpaRepository<SubscriptionTrial, String> {
    Optional<SubscriptionTrial> findByFeature(String feature);
}
