package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.net.URLEncoder;
import java.util.List;
import java.util.Scanner;

public class KwCheck {
    static final String[] KEYWORDS = {"Selenium", "Selenium Automation", "Java",
        "Core Java", "Jira", "Agile Methodology", "opkey", "Testng"};

    public static void main(String[] args) throws Exception {
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--user-data-dir=C:\\Users\\Faizan\\job-bot\\chrome-profile-foundit");
        o.addArguments("--remote-allow-origins=*");
        WebDriver d = new ChromeDriver(o);
        Scanner in = new Scanner(System.in);
        try {
            for (String k : KEYWORDS) {
                String u = "https://www.foundit.in/srp/results?query="
                    + URLEncoder.encode(k, "UTF-8")
                    + "&experienceRanges=2%7E2&experience=2";
                d.get(u);
                Thread.sleep(6000);
                System.out.println("KW [" + k + "] TITLE: " + d.getTitle());
                List<WebElement> t = d.findElements(By.cssSelector("div[class*='jobTitle']"));
                System.out.println("KW [" + k + "] page1 cards = " + t.size());
                for (int i = 0; i < Math.min(3, t.size()); i++) {
                    System.out.println("KW [" + k + "] JOB" + i + ": "
                        + t.get(i).getText().replace("\n", " "));
                }
            }
            System.out.println("Press ENTER to close");
            in.nextLine();
        } catch (Exception e) {
            System.out.println("SESSION ERROR: " + e.getClass().getSimpleName());
        } finally {
            try { d.quit(); } catch (Exception ignore) { }
        }
    }
}