package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.List;
import java.util.Scanner;

public class QuickTest {
    static final String TARGET = "Quality Analysis";

    public static void main(String[] args) throws Exception {
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--user-data-dir=C:\\Users\\Faizan\\job-bot\\chrome-profile-foundit");
        o.addArguments("--remote-allow-origins=*");
        WebDriver d = new ChromeDriver(o);
        Scanner in = new Scanner(System.in);
        try {
            d.get(App.URL);
            Thread.sleep(5000);
            if (Page.waitList(d)) {
                Thread.sleep(2000);
                System.out.println("LOADED TITLE: " + d.getTitle());
                boolean done = false;
                for (int p : new int[] {5, 4, 6, 3, 7, 2, 8, 1, 9, 10}) {
                    if (!done && Page.goPage(d, p)) done = tryPage(d, p);
                }
                if (!done) System.out.println("TARGET NOT FOUND");
            } else {
                System.out.println("LIST NOT READY, title: " + d.getTitle());
            }
            Beep.done();
            System.out.println("Press ENTER to close");
            in.nextLine();
        } catch (Exception e) {
            System.out.println("SESSION ERROR: " + e.getClass().getSimpleName());
        } finally {
            try { d.quit(); } catch (Exception ignore) { }
        }
    }

    static boolean tryPage(WebDriver d, int page) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) d;
        int n = Page.stable(d);
        System.out.println("PAGE " + page + " cards=" + n);
        int errs = 0;
        for (int i = 0; i < n && errs < 3; i++) {
            try {
                List<WebElement> all = d.findElements(Page.TITLE);
                if (i >= all.size()) break;
                WebElement t = all.get(i);
                String title = t.getText().replace("\n", " ");
                if (!title.equals(TARGET)) continue;
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", t);
                t.click();
                Thread.sleep(2500);
                List<WebElement> jd = d.findElements(By.cssSelector("[class*='jobDescription']"));
                String text = jd.isEmpty() ? "" : jd.get(0).getText();
                String btns = String.valueOf(js.executeScript(Page.BTNS, t));
                String v = Match.verdict(title, text);
                System.out.println("TARGET p" + page + " JOB" + i + " | " + v + " | " + btns);
                if (v.equals("PASS") && btns.contains("Quick Apply")) {
                    Probe.apply(d);
                    return true;
                }
            } catch (Exception e) {
                errs++;
                System.out.println("p" + page + " JOB" + i + " ERR " + e.getClass().getSimpleName());
            }
        }
        return false;
    }
}