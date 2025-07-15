package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findByEmailAndCodeAndPurposeAndVerifiedFalse(String email, String code, String purpose);

    Optional<Otp> findFirstByEmailAndPurposeAndVerifiedFalseOrderByCreatedAtDesc(String email, String purpose);

    void deleteByEmailAndPurpose(String email, String purpose);

    void deleteByExpiresAtBefore(LocalDateTime dateTime);
}
