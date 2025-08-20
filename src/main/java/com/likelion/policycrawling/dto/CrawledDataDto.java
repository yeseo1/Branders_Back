package com.likelion.policycrawling.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CrawledDataDto {

    private String title;
    private String period;
    private String policyId;

    public CrawledDataDto(String title, String period, String policyId) {
        this.title = title;
        this.period = period;
        this.policyId = policyId;
    }
}