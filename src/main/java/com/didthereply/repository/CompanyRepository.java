package com.didthereply.repository;

import com.didthereply.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByLinkedinSlug(String linkedinSlug);
}
