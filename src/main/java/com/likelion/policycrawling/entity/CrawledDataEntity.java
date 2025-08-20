package com.likelion.policycrawling.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "crawled_data")
public class CrawledDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String period;

    @Column(length = 1000)
    private String policyId;

    public CrawledDataEntity() {}

    public CrawledDataEntity(String title, String period, String policyId) {
        this.title = title;
        this.period = period;
        this.policyId = policyId;
    }

}