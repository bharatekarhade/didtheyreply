package com.didthereply.controller;

import com.didthereply.Service.VoteService;
import com.didthereply.dto.VoteDto.VoteRequest;
import com.didthereply.dto.VoteDto.StatsResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final VoteService voteService;

    public CompanyController(VoteService voteService){
        this.voteService = voteService;
    }

    @GetMapping("/{slug}/stats")
    public StatsResponse getStats(
            @PathVariable String slug,
            @RequestParam(required = false) String deviceId
    ) {
        return voteService.getStats(slug,deviceId);
    }

    @PostMapping("/{slug}/votes")
    public StatsResponse submitVote(
            @PathVariable String slug,
            @RequestBody VoteRequest voteRequest
    ) {
        return voteService.submitVote(slug, voteRequest);
    }
}
