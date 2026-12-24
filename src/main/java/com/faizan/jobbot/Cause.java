package com.faizan.jobbot;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Cause {
    static List<String> base;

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
                base = AppliedList.read(d);
                System.out.println("BASELINE count=" + base.size());
                run(d);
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

    static boolean check(WebDriver d, String step) throws Exception {
        List<String> now = AppliedList.read(d);
        List<String> added = new ArrayList<>(now);
        added.removeAll(base);
        System.out.println("STEP " + step + " | count=" + now.size() + " | new=" + added);
        if (!added.isEmpty()) System.out.println("GROWTH after step: " + step);
        return added.isEmpty();
    }

    static void run(WebDriver d) throws Exception {
        Thread.sleep(60000);
        if (!check(d, "idle 60 seconds")) return;
        if (!Page.goPage(d, 2)) return;
        if (!check(d, "page 2 opened")) return;
        JavascriptExecutor js = (JavascriptExecutor) d;
        for (int i = 0; i < 3; i++) {
            List<WebElement> all = d.findElements(Page.TITLE);
            if (i >= all.size()) break;
            WebElement t = all.get(i);
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", t);
            t.click();
            Thread.sleep(2500);
            if (!check(d, "title " + i + " opened")) return;
        }
        System.out.println("NO GROWTH in any step");
    }
}