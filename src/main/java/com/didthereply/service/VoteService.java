package com.didthereply.service;

import com.didthereply.entity.Company;
import com.didthereply.entity.Vote;
import com.didthereply.entity.VoteStatus;
import com.didthereply.repository.CompanyRepository;
import com.didthereply.repository.VoteRepository;
import com.didthereply.dto.VoteDto.VoteRequest;
import com.didthereply.dto.VoteDto.StatsResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VoteService {

    private final CompanyRepository companyRepository;
    private final VoteRepository voteRepository;

   public VoteService(CompanyRepository companyRepository, VoteRepository voteRepository){
       this.companyRepository = companyRepository;
       this.voteRepository = voteRepository;
   }

   @Transactional
   public StatsResponse submitVote(String slug, VoteRequest request){
       Company company = companyRepository.findByLinkedinSlug(slug)
               .orElseGet(() -> {
                   Company newCompany = new Company();
                   newCompany.setLinkedinSlug(slug);
                   newCompany.setDisplayName(request.displayName);
                   newCompany.setLogoUrl(request.logoUrl);
                   return companyRepository.save(newCompany);
               });

       Vote vote = voteRepository.findByCompanyAndDeviceId(company, request.deviceId)
               .orElseGet(Vote::new);

       vote.setCompany(company);
       vote.setDeviceId(request.deviceId);
       vote.setStatus(request.status);
       voteRepository.save(vote);
       return buildStatsResponse(company, request.deviceId);
   }


    public StatsResponse getStats(String slug, String deviceId) {
        Company company = companyRepository.findByLinkedinSlug(slug)
                .orElse(null);

        if (company == null) {
            // company not seen before — return zeroed stats, no error
            return new StatsResponse(slug, null, 0, 0, null);
        }

        return buildStatsResponse(company, deviceId);
    }


    private StatsResponse buildStatsResponse(Company company, String deviceId) {
        long heardBack = voteRepository.countByCompanyAndStatus(company, VoteStatus.HEARD_BACK);
        long noResponse = voteRepository.countByCompanyAndStatus(company, VoteStatus.NO_RESPONSE_YET);

        VoteStatus userStatus = voteRepository.findByCompanyAndDeviceId(company, deviceId)
                .map(Vote::getStatus)
                .orElse(null);

        return new StatsResponse(
                company.getLinkedinSlug(),
                company.getDisplayName(),
                heardBack,
                noResponse,
                userStatus
        );
    }
}
