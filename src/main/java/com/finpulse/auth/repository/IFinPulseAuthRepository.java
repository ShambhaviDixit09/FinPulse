package com.finpulse.auth.repository;

import com.finpulse.auth.etity.FinPulseAuthEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IFinPulseAuthRepository extends JpaRepository<FinPulseAuthEntity, Long> {
    Optional<FinPulseAuthEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}
