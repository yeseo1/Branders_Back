package com.likelion.policycrawling.controller;

import com.likelion.policycrawling.dto.CrawledDataDto;
import com.likelion.policycrawling.service.CrawlingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crawl")
public class CrawlingController {

    private final CrawlingService crawlingService;

    public CrawlingController(CrawlingService crawlingService) {
        this.crawlingService = crawlingService;
    }

    @PostMapping("/run")
    public ResponseEntity<List<CrawledDataDto>> crawlAndSave() {
        return ResponseEntity.ok(crawlingService.crawlAndSave());
    }

    @GetMapping("/all")
    public ResponseEntity<List<CrawledDataDto>> getAll() {
        return ResponseEntity.ok(crawlingService.getAllData());
    }

    @DeleteMapping("/delete/all")
    public ResponseEntity<String> deleteAll() {
        crawlingService.deleteAllData();
        return ResponseEntity.ok("모든 데이터를 삭제했습니다.");
    }

    @DeleteMapping("/delete/title")
    public ResponseEntity<String> deleteByTitle(@RequestParam String title) {
        crawlingService.deleteByTitle(title);
        return ResponseEntity.ok("제목 '" + title + "'에 해당하는 데이터를 삭제했습니다.");
    }
}