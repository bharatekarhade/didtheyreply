package com.didthereply.repository;

import com.didthereply.entity.Company;
import com.didthereply.entity.Vote;
import com.didthereply.entity.VoteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    Optional<Vote> findByCompanyAndDeviceId(Company company, String deviceId);

    long countByCompanyAndStatus(Company company, VoteStatus status);
}
