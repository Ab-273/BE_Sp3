package com.bej.user.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "user_addresses", indexes = {
        @Index(name = "idx_address_user_id", columnList = "userId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String userId; // references user_profiles.id (No FK / No JOIN)

    @Column(nullable = false, length = 150)
    String recipientName;

    @Column(nullable = false, length = 20)
    String phoneNumber;

    @Column(length = 100)
    String province;

    @Column(length = 100)
    String district;

    @Column(length = 100)
    String ward;

    @Column(nullable = false, length = 255)
    String streetDetail;

    @Builder.Default
    boolean isDefault = false;

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
