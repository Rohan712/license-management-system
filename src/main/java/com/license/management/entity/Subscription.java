package com.license.management.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "subscriptions", indexes = {
	@Index(name = "idx_subscriptions_customer_id", columnList = "customer_id"),
	@Index(name = "idx_subscriptions_pack_id", columnList = "pack_id"),
	@Index(name = "idx_subscriptions_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@ManyToOne
	@JoinColumn(name = "pack_id", nullable = false)
	private SubscriptionPack pack;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	private SubscriptionStatus status = SubscriptionStatus.REQUESTED;

	@Column(name = "requested_at")
	@Builder.Default
	private OffsetDateTime requestedAt = OffsetDateTime.now();

	@Column(name = "approved_at")
	private OffsetDateTime approvedAt;

	@Column(name = "assigned_at")
	private OffsetDateTime assignedAt;

	@Column(name = "expires_at")
	private OffsetDateTime expiresAt;

	@Column(name = "deactivated_at")
	private OffsetDateTime deactivatedAt;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private OffsetDateTime createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private OffsetDateTime updatedAt;

	public enum SubscriptionStatus {
		REQUESTED, APPROVED, ACTIVE, INACTIVE, EXPIRED
	}
}

