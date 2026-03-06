package com.msr.smartler.adminportal.repository;

import com.msr.smartler.adminportal.entity.Otp;
import com.msr.smartler.adminportal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    @Query("SELECT o FROM Otp o WHERE o.user.id = :userId AND o.used = false AND o.expiryTime > :now ORDER BY o.expiryTime DESC")
    List<Otp> findValidOtpsByUserId(@Param("userId") Long userId, @Param("now") Instant now);

    List<Otp> findByUserAndUsedFalse(User user);

    @Modifying
    @Query("UPDATE Otp o SET o.used = true WHERE o.id = :id")
    void markAsUsed(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Otp o SET o.used = true WHERE o.user.id = :userId AND o.used = false")
    void markAllUsedByUserId(@Param("userId") Long userId);
}
