package com.didthereply.Repository;

import com.didthereply.Entity.Company;
import com.didthereply.Entity.Vote;
import com.didthereply.Entity.VoteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    Optional<Vote> findByCompanyAndDeviceId(Company company, String deviceId);

    long countByCompanyAndStatus(Company company, VoteStatus status);
}
