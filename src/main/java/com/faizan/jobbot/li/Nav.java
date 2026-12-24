package com.faizan.jobbot.li;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class Nav {
    static final String FIND = """
        var want = arguments[0];
        var bs = document.querySelectorAll('dialog button');
        for (var i = 0; i < bs.length; i++) {
          var t = (bs[i].innerText || '').trim().toLowerCase();
          if (want.indexOf('|' + t + '|') >= 0) { return bs[i]; }
        }
        return null;
        """;

    static WebElement find(WebDriver d, String names) {
        return (WebElement) ((JavascriptExecutor) d).executeScript(FIND, names);
    }

    static WebElement submitBtn(WebDriver d) {
        List<WebElement> l = d.findElements(By.cssSelector("dialog button[data-view-name='submit-unify']"));
        if (!l.isEmpty()) return l.get(0);
        return find(d, "|submit application|");
    }

    static boolean next(WebDriver d) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) d;
        List<WebElement> nb = d.findElements(By.cssSelector(Steps.NEXT));
        WebElement b = nb.isEmpty() ? find(d, "|next|review|") : nb.get(0);
        if (b == null) {
            System.out.println("NAV: no Next/Review button. Page contents:");
            System.out.println((String) js.executeScript(Js2.READ));
            return false;
        }
        String bt = b.getText().trim();
        System.out.println("PRIMARY BUTTON: " + bt);
        if (!(bt.equalsIgnoreCase("Next") || bt.equalsIgnoreCase("Review"))) {
            System.out.println("STOP: primary button is " + bt);
            return false;
        }
        b.click();
        Thread.sleep(2500);
        return true;
    }
}