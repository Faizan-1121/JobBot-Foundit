package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.List;
import java.util.Scanner;

public class Dash {
    static final String AROUND = "var e=arguments[0],n=e.innerText.length;"
        + "for(var i=0;i<6&&e.parentElement;i++){e=e.parentElement;"
        + "var t=e.innerText.length;if(t>n+15&&t<400)return e.innerText.replace(/\\s+/g,' ');}"
        + "return 'none';";

    public static void main(String[] args) throws Exception {
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--user-data-dir=C:\\Users\\Faizan\\job-bot\\chrome-profile-foundit");
        o.addArguments("--remote-allow-origins=*");
        WebDriver d = new ChromeDriver(o);
        Scanner in = new Scanner(System.in);
        try {
            d.get("https://www.foundit.in/seeker/dashboard");
            Thread.sleep(8000);
            By tab = By.xpath("//a[normalize-space()='Applied jobs']"
                + " | //span[normalize-space()='Applied jobs']");
            List<WebElement> tabs = d.findElements(tab);
            System.out.println("COUNT Applied jobs tab = " + tabs.size());
            if (!tabs.isEmpty()) {
                ((JavascriptExecutor) d).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", tabs.get(0));
                Thread.sleep(500);
                tabs.get(0).click();
                Thread.sleep(6000);
            }
            show(d);
            Beep.done();
            System.out.println("Press ENTER to close");
            in.nextLine();
        } catch (Exception e) {
            System.out.println("SESSION ERROR: " + e.getClass().getSimpleName());
        } finally {
            try { d.quit(); } catch (Exception ignore) { }
        }
    }

    static void show(WebDriver d) {
        JavascriptExecutor js = (JavascriptExecutor) d;
        System.out.println("URL: " + d.getCurrentUrl().split("\\?")[0]);
        List<WebElement> jobs = d.findElements(By.cssSelector("a[href*='/job/']"));
        System.out.println("COUNT job links = " + jobs.size());
        for (int i = 0; i < Math.min(12, jobs.size()); i++) {
            String s = String.valueOf(js.executeScript(AROUND, jobs.get(i)));
            if (s.length() > 200) s = s.substring(0, 200);
            System.out.println("JOB" + i + ": " + s);
        }
        By more = By.xpath("//*[normalize-space()='View all' or normalize-space()='See all'"
            + " or normalize-space()='View All' or normalize-space()='Next']");
        System.out.println("COUNT view-all/next = " + d.findElements(more).size());
    }
}