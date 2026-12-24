package com.faizan.jobbot.li;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;
import java.util.Set;

public class LiApply {
    static final String EASY = "button[data-view-name='job-apply-button'], button[aria-label='Easy Apply to this job'], a[aria-label='Easy Apply to this job']"; // Easy Apply
    static final String EXTERNAL = "//*[(self::a or self::button) and (normalize-space(.)='Apply' or starts-with(@aria-label,'Apply to'))]"; // company-site Apply

    public static String run(WebDriver d, String title, boolean live) {    // entry from Foundit bot
        try {
            JavascriptExecutor js = (JavascriptExecutor) d;                // js helper
            Thread.sleep(4000);                                            // page load
            if (Applied.is(js)) return "already_applied";                  // done earlier
            for (WebElement e : d.findElements(By.cssSelector(EASY))) {    // Easy Apply present
                if (!e.isDisplayed()) continue;                            // skip hidden
                e.click();                                                 // open dialog
                if (!WaitForm.ready(d)) return "error";                    // dialog missing
                return form(d, js, title, live);                           // fill form
            }
            for (WebElement e : d.findElements(By.xpath(EXTERNAL))) {      // external Apply
                if (!e.isDisplayed()) continue;                            // skip hidden
                Set<String> before = d.getWindowHandles();                 // tabs before
                e.click();                                                 // open company site
                Thread.sleep(3000);                                        // wait
                for (WebElement c : d.findElements(By.xpath("//button[normalize-space(.)='Continue'] | //a[normalize-space(.)='Continue']"))) { c.click(); break; } // popup
                Thread.sleep(3000);                                        // wait
                for (String h : d.getWindowHandles()) if (!before.contains(h)) d.switchTo().window(h); // new tab
                return "external";                                         // AI takes over
            }
            System.out.println("LI no Apply button");                      // log
            return "no_button";                                            // nothing to click
        } catch (Exception e) {
            System.out.println("LI ERR " + e.getClass().getSimpleName());  // log
            return "error";                                                // failed
        }
    }

    static String form(WebDriver d, JavascriptExecutor js, String title, boolean live) throws Exception {
        String last = "";                                                  // previous page
        for (int p = 1; p <= 10; p++) {                                    // page loop
            String ind = (String) js.executeScript(Steps.IND);             // page indicator
            if (ind.equals(last) && !ind.equals("none")) return "error";   // stuck
            last = ind;                                                    // remember
            if ("WORKEXP".equals(js.executeScript(Js.PAGE)) && Nav.submitBtn(d) == null) { // experience page
                if (!Steps.workExp(d, js, ind)) return "error";            // failed
                continue;                                                  // next page
            }
            Steps.fixEmail(d);                                             // email
            List<String> unknown = Filler.fillPage(d, js);                 // text and selects
            unknown.addAll(Radios.fill(d, js));                            // radios
            NoticeFix.run(d, js);                                          // notice period
            DateFix.run(d, js);                                            // dates
            if (!unknown.isEmpty()) {                                      // unknown questions
                Notes.add(Notes.newRunFile("foundit"), title, d.getCurrentUrl(), unknown); // save them
                return "needs_input";                                      // user answers
            }
            Consent.tick(d, js);                                           // consent boxes
            WebElement submit = Nav.submitBtn(d);                          // submit button
            if (submit != null) {                                          // last page
                if (!live) return "would_apply";                           // dry run
                submit.click();                                            // send
                Thread.sleep(5000);                                        // wait
                String body = d.findElement(By.tagName("body")).getText().toLowerCase(); // page text
                return body.contains("application sent") || body.contains("application was sent") || PageCheck.sent(js)
                    ? "applied" : "submit_unconfirmed";                    // verified or not
            }
            if (!Steps.next(d)) return "error";                            // no Next
        }
        return "error";                                                    // too many pages
    }
}
