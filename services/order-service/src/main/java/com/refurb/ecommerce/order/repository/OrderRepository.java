package com.refurb.ecommerce.order.repository;

import com.refurb.ecommerce.order.domain.OrderEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    List<OrderEntity> findByUserIdOrderByCreatedAtDesc(String userId);
    Optional<OrderEntity> findByRazorpayOrderId(String razorpayOrderId);
}

