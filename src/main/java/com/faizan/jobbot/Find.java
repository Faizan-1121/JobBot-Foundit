package com.faizan.jobbot;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.List;
import java.util.Scanner;

public class Find {
    static final String TARGET = "quality analysis";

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
                int found = 0;
                for (int p = 1; p <= 10; p++) {
                    if (p > 1 && !Page.goPage(d, p)) break;
                    found += scan(d, p);
                }
                System.out.println("TOTAL matches=" + found);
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

    static int scan(WebDriver d, int page) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) d;
        int n = Page.stable(d);
        int found = 0;
        for (int i = 0; i < n; i++) {
            try {
                List<WebElement> all = d.findElements(Page.TITLE);
                if (i >= all.size()) break;
                WebElement t = all.get(i);
                String title = t.getText().replace("\n", " ");
                if (!title.toLowerCase().contains(TARGET)) continue;
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", t);
                t.click();
                Thread.sleep(2500);
                found++;
                System.out.println("FOUND p" + page + " JOB" + i + " | " + title
                    + " | " + js.executeScript(Page.BTNS, t));
            } catch (Exception e) {
                System.out.println("p" + page + " JOB" + i + " ERR " + e.getClass().getSimpleName());
            }
        }
        System.out.println("PAGE " + page + " cards=" + n);
        return found;
    }
}