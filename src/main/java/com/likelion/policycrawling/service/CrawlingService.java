package com.likelion.policycrawling.service;

import com.likelion.policycrawling.dto.CrawledDataDto;
import com.likelion.policycrawling.entity.CrawledDataEntity;
import com.likelion.policycrawling.repository.CrawledDataRepository;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class CrawlingService {

    private final CrawledDataRepository crawledDataRepository;

    @Value("${chrome.driver.path}")
    private String chromeDriverPath;

    public CrawlingService(CrawledDataRepository crawledDataRepository) {
        this.crawledDataRepository = crawledDataRepository;
    }

    public List<CrawledDataDto> crawlAndSave() {
        System.setProperty("webdriver.chrome.driver", chromeDriverPath);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--no-sandbox");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        List<CrawledDataDto> rawList = new ArrayList<>();

        try {
            driver.get("https://bigdata.sbiz.or.kr/#/sprtBiz");
            wait.until(wd -> ((JavascriptExecutor) wd)
                    .executeScript("return document.readyState").equals("complete"));

            // 모든 페이지 순회
            while (true) {
                // 카드 로딩 대기
                wait.until(ExpectedConditions
                        .presenceOfAllElementsLocatedBy(By.cssSelector(".gallery-loop > div")));
                List<WebElement> cards = driver.findElements(By.cssSelector(".gallery-loop > div"));

                // 각 카드에서 부분 데이터 수집
                for (WebElement card : cards) {
                    String title    = extractByCss(card, ".reBoxCon h2",    "제목 없음");
                    String period   = extractByCss(card, ".reBoxBot > span", "기간 없음");
                    String policyId = extractByCss(card, ".reBoxBot > div",  "ID 없음");
                    rawList.add(new CrawledDataDto(title, period, policyId));
                }

                // 다음 페이지 버튼 찾기 (Quasar-pagination)
                try {
                    WebElement pagination = driver.findElement(By.cssSelector(".q-pagination"));
                    List<WebElement> pageBtns = pagination.findElements(
                            By.cssSelector("button.q-btn")
                    );
                    WebElement nextBtn = pageBtns.get(pageBtns.size() - 1);

                    // 비활성화 상태면 종료
                    String ariaDisabled = nextBtn.getAttribute("aria-disabled");
                    if ("true".equals(ariaDisabled)
                            || nextBtn.getAttribute("class").contains("q-btn--disabled")) {
                        break;
                    }

                    // 다음 페이지로 이동
                    nextBtn.click();
                    wait.until(ExpectedConditions.stalenessOf(cards.get(0)));
                    wait.until(wd -> ((JavascriptExecutor) wd)
                            .executeScript("return document.readyState").equals("complete"));
                } catch (NoSuchElementException ex) {
                    // pagination이 없거나 구조가 다르면 종료
                    break;
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("크롤링 중 오류 발생", e);
        } finally {
            driver.quit();
        }

        // 수집된 rawList를 병합
        List<CrawledDataDto> merged = new ArrayList<>();
        CrawledDataDto current = null;
        for (CrawledDataDto part : rawList) {
            boolean hasTitle    = !part.getTitle().equals("제목 없음");
            boolean hasPeriod   = !part.getPeriod().equals("기간 없음");
            boolean hasPolicyId = !part.getPolicyId().equals("ID 없음");

            if (hasTitle) {
                if (current != null) {
                    merged.add(current);
                }
                current = new CrawledDataDto(
                        part.getTitle(),
                        hasPeriod   ? part.getPeriod()   : "기간 없음",
                        hasPolicyId ? part.getPolicyId() : "ID 없음"
                );
            } else if (current != null) {
                if (hasPeriod)   current.setPeriod(part.getPeriod());
                if (hasPolicyId) current.setPolicyId(part.getPolicyId());
            }
        }
        if (current != null) {
            merged.add(current);
        }

        // DB에 저장 (중복 제목 체크)
        for (CrawledDataDto dto : merged) {
            if (!crawledDataRepository.existsByTitle(dto.getTitle())) {
                CrawledDataEntity entity = new CrawledDataEntity(
                        dto.getTitle(), dto.getPeriod(), dto.getPolicyId()
                );
                crawledDataRepository.save(entity);
            }
        }

        return merged;
    }

    private String extractByCss(WebElement parent, String css, String defaultTxt) {
        try {
            return parent.findElement(By.cssSelector(css)).getText().trim();
        } catch (NoSuchElementException e) {
            return defaultTxt;
        }
    }

    public List<CrawledDataDto> getAllData() {
        return crawledDataRepository.findAll().stream()
                .map(e -> new CrawledDataDto(e.getTitle(), e.getPeriod(), e.getPolicyId()))
                .toList();
    }

    public void deleteAllData() {
        crawledDataRepository.deleteAll();
    }

    public void deleteByTitle(String title) {
        if (crawledDataRepository.existsByTitle(title)) {
            crawledDataRepository.deleteByTitle(title);
        } else {
            throw new IllegalArgumentException("해당 제목의 데이터가 존재하지 않습니다: " + title);
        }
    }
}