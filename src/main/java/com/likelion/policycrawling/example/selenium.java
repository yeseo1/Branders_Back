package com.likelion.policycrawling.example;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class selenium {

    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver-win64\\chromedriver.exe");
        WebDriver driver = new ChromeDriver();
        driver.get("https://bigdata.sbiz.or.kr/#/sprtBiz");
        System.out.println("페이지 제목: " + driver.getTitle());
        driver.quit();
    }
}