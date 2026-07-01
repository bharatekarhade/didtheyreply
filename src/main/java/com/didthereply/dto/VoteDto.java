package com.didthereply.dto;

import com.didthereply.entity.VoteStatus;

public class VoteDto {

    public static class VoteRequest{
        public String deviceId;
        public VoteStatus status;
        public String displayName;
        public String logoUrl;
    }

    public static class StatsResponse{
        public String slug;
        public String displayName;
        public long heardBackCount;
        public long noResponseCount;
        public VoteStatus userStatus;

        public StatsResponse(String slug, String displayName, long heardBackCount, long noResponseCount, VoteStatus userStatus){
            this.slug = slug;
            this.displayName = displayName;
            this.heardBackCount = heardBackCount;
            this.noResponseCount = noResponseCount;
            this.userStatus = userStatus;
        }
    }
}
