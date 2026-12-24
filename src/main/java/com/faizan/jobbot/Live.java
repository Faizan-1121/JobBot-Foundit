package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.ArrayList;
import java.util.List;

public class Live {
    static String why = "";                                     // block reason

    static String block(String reason) {                        // block helper
        why = reason;                                           // store reason
        System.out.println("LIVE blocked, " + reason);          // log
        return "apply_blocked";                                 // blocked status
    }

    static boolean confirmed(WebDriver d) {                     // poll confirmation
        for (int i = 0; i < 15; i++) {                          // up to ~15s
            try {
                for (WebElement e : d.findElements(By.xpath("//button[normalize-space()='Applied']"))) {
                    if (e.isDisplayed()) return true;           // Applied button visible
                }
                String body = d.findElement(By.tagName("body")).getText().toLowerCase(); // page text
                if (body.contains("applied successfully")
                    || body.contains("application sent")
                    || body.contains("application submitted")
                    || body.contains("successfully applied")) return true; // confirmation text
            } catch (Exception ignored) { }                     // ignore transient
            Control.hold(1000);                                 // wait
        }
        return false;                                           // not confirmed
    }

    static boolean dialogHasQuestions(WebDriver d) {            // detect Quick Apply extra questions
        try {
            List<WebElement> q = d.findElements(By.cssSelector(
                "div[role='dialog'] input[type='radio'], div[role='dialog'] select, "
                + "div[role='dialog'] input[type='text'], div[role='dialog'] textarea, "
                + "[class*='modal'] input[type='radio'], [class*='modal'] select")); // question fields
            for (WebElement e : q) {                            // check visible
                try { if (e.isDisplayed()) return true; } catch (Exception ignored) { } // visible
            }
            return false;                                       // none
        } catch (Exception e) {
            return false;                                       // safe
        }
    }

    static String apply(WebDriver d, String title) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) d;         // js helper
        why = "";                                               // reset reason
        Cover.clearBanner(d);                                   // clear banner
        List<WebElement> vis = new ArrayList<>();               // visible quick apply buttons
        By b = By.xpath("//button[normalize-space()='Quick Apply']"); // quick apply
        for (WebElement e : d.findElements(b)) if (e.isDisplayed()) vis.add(e); // collect
        if (vis.size() != 1) return block("visible Quick Apply buttons = " + vis.size()); // invalid
        String c = Cover.top(d, vis.get(0));                    // check covered
        if (!c.equals("FREE") && c.toLowerCase().contains("cookie")) { // cookie banner
            Cover.clearBanner(d);                               // clear
            c = Cover.top(d, vis.get(0));                       // recheck
        }
        if (!c.equals("FREE")) return block("Quick Apply covered by " + c); // covered
        js.executeScript("arguments[0].style.outline='3px solid red';", vis.get(0)); // highlight
        System.out.println("LIVE CLICKING Quick Apply on: " + title); // log
        vis.get(0).click();                                     // click quick apply
        Control.hold(4000);                                     // wait dialog
        if (dialogHasQuestions(d)) {                            // extra questions present
            System.out.println("LIVE needs_input: Quick Apply dialog has questions for " + title); // log
            return "needs_input";                               // needs user input
        }
        if (confirmed(d)) return "applied";                     // confirm applied
        return "apply_unconfirmed";                             // unconfirmed
    }
}