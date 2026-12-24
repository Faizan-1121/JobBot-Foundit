package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class Page {
    static final By TITLE = By.cssSelector("div[class*='jobTitle']");
    static final String BTNS = "var c=arguments[0].closest('[class*=srpResultCardContainer]');"
        + "var o=[];var all=document.querySelectorAll('button');"
        + "for(var i=0;i<all.length;i++){var b=all[i];var r=b.getBoundingClientRect();"
        + "if(r.width==0||r.height==0)continue;var s=b.innerText.replace(/\\s+/g,' ').trim();"
        + "if(!/appl/i.test(s)&&!/quickapply/i.test(b.className))continue;"
        + "o.push(s+'['+String(b.className).substring(0,18)"
        + "+(c&&c.contains(b)?',card':',other')+']');}return o.join(' ; ');";

    static boolean waitList(WebDriver d) throws Exception {
        for (int s = 0; s < 90 && !Control.stopped(); s += 2) {
            if (!d.findElements(TITLE).isEmpty() && d.getTitle().contains("Results Found")) {
                return true;
            }
            Control.sleep(2000);
        }
        return false;
    }

    static int stable(WebDriver d) throws Exception {
        int last = -1;
        for (int s = 0; s < 15 && !Control.stopped(); s++) {
            int n = d.findElements(TITLE).size();
            if (n == last && n > 0 && n <= 30) return n;
            last = n;
            Control.sleep(1000);
        }
        return d.findElements(TITLE).size();
    }

    static String firstTitle(WebDriver d) {
        List<WebElement> t = d.findElements(TITLE);
        try {
            return t.isEmpty() ? "" : t.get(0).getText();
        } catch (Exception e) {
            return "";
        }
    }

    static boolean goPage(WebDriver d, int page) throws Exception {
        if (Control.stopped()) return false;
        JavascriptExecutor js = (JavascriptExecutor) d;
        String first = firstTitle(d);
        By b = By.xpath("//*[contains(@class,'agination')]//*[normalize-space(text())='"
            + page + "']");
        for (WebElement p : d.findElements(b)) {
            if (!p.isDisplayed()) continue;
            try {
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", p);
                Control.sleep(500);
                p.click();
            } catch (Exception e) {
                System.out.println("PAGE " + page + " CLICK FAILED: " + e.getClass().getSimpleName());
                return false;
            }
            for (int s = 0; s < 12 && !Control.stopped(); s++) {
                Control.sleep(1000);
                if (!firstTitle(d).equals(first)) break;
            }
            stable(d);
            return true;
        }
        System.out.println("PAGE " + page + " BUTTON NOT FOUND");
        return false;
    }
}