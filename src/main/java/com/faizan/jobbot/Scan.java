package com.faizan.jobbot;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Scan {
    static final Map<String, Integer> C = new TreeMap<>();      // counters per status
    static int n;                                               // processed item count

    static void reset() {
        C.clear();                                              // reset counters
        Judge.mine.clear();                                     // reset applied titles
        Store.reset();                                          // reset result store
        n = 0;                                                  // reset item counter
        AppliedJobsStore.load();                                // load today's applied IDs
    }

    static void add(String k) { C.merge(k, 1, Integer::sum); }  // increment status counter

    static int used() {                                         // counted session total
        return C.getOrDefault("applied", 0)
            + C.getOrDefault("apply_unconfirmed", 0)
            + C.getOrDefault("apply_blocked", 0)
            + C.getOrDefault("no_button", 0)
            + C.getOrDefault("needs_input", 0)
            + C.getOrDefault("error", 0);                       // only counted outcomes
    }

    static void record(WebDriver d, String title, String st, String why, WebElement t) {
        String cat = Outcome.category(st);                      // category
        boolean shot = cat.equals("Failed") || cat.equals("External")
            || cat.equals("Skipped") || cat.equals("Needs input"); // screenshot needed
        String path = "";                                       // shot path
        if (shot) {
            if (t != null) {
                try {
                    ((JavascriptExecutor) d).executeScript(
                        "arguments[0].style.outline='3px solid red';", t); // highlight
                } catch (Exception e) { }                       // ignore
            }
            path = Shot.take(d, title);                         // capture
        }
        Store.add(title, st, why, path);                        // store result
        Events.outcome(title, st, why);                         // event
    }

    static String jobIdOf(JavascriptExecutor js, WebElement t) {
        try {
            Object v = js.executeScript(
                "var c=arguments[0].closest('[class*=srpResultCardContainer]');"
                + "if(!c)return '';var e=c.querySelector('[id]');"
                + "return e?e.id:'';", t);                      // card id
            return String.valueOf(v).trim();                    // clean
        } catch (Exception e) {
            return "";                                          // empty
        }
    }

    static void job(WebDriver d, int page, int i, int total) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) d;         // js helper
        List<WebElement> all = d.findElements(Page.TITLE);      // re-fetch titles
        if (i >= all.size()) throw new IllegalStateException("gone"); // card gone
        WebElement t = all.get(i);                              // title element
        String title = t.getText().replace("\n", " ");          // clean title
        String jobId = jobIdOf(js, t);                          // foundit job id
        Control.waitIfPaused();                                 // pause
        Events.item(++n, total, title);                         // item event
        Events.step(1, 4, "Opening");                           // step 1
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", t); // scroll
        String blk = Match.blocked(title);                      // keyword block
        String st;                                              // status
        if (!jobId.isEmpty() && AppliedJobsStore.contains(jobId)) {
            st = "already_applied";                             // local store hit
        } else if (blk != null) {
            st = "skipped_title_" + blk.replace(' ', '_');      // skipped title
        } else {
            t.click();                                          // open card
            Control.hold(2500);                                 // wait
            Events.step(2, 4, "Reading");                       // step 2
            List<WebElement> again = d.findElements(Page.TITLE); // re-fetch
            WebElement now = i < again.size() ? again.get(i) : t; // current card
            String btns = String.valueOf(js.executeScript(Page.BTNS, now)); // buttons
            Events.step(3, 4, "Deciding");                      // step 3
            st = Judge.status(btns);                            // decide status
            if (st.equals("already_applied")) AppliedJobsStore.add(jobId, st); // record
            if (st.equals("external_apply")) {                  // external flow disabled
                st = "external_apply";                          // keep status, do not run AI
            }
            if (st.equals("would_apply") && Settings.live) st = Judge.apply(d, title); // live quick apply
            if (st.equals("applied")) AppliedJobsStore.add(jobId, st); // record applied
        }
        add(st);                                                // count status
        Events.step(4, 4, "Done");                              // step 4
        try {
            List<WebElement> refetch = d.findElements(Page.TITLE); // re-fetch
            WebElement el = i < refetch.size() ? refetch.get(i) : t; // safe element
            record(d, title, st, Judge.why(st), el);            // record
        } catch (Exception e) {
            record(d, title, st, Judge.why(st), null);          // fallback
        }
        if (!st.startsWith("skipped_") && !st.equals("external_apply")) {
            System.out.println("JOB p" + page + " #" + i + " | " + title + " | " + st); // log
        }
    }

    static void run(WebDriver d, int total) throws Exception {
        for (int page = 1; page <= App.PAGES && !Control.stopped(); page++) {
            if (page > 1 && !Page.goPage(d, page)) break;       // next page
            int cards = Page.stable(d);                         // stable cards
            int errs = 0;                                       // error counter
            for (int i = 0; i < cards && errs < 3; i++) {
                if (Control.stopped() || used() >= Settings.cap) return; // stop on cap
                try {
                    job(d, page, i, total);                     // process
                } catch (NoSuchSessionException e) {
                    System.out.println("SESSION LOST, stopping"); // session lost
                    Control.requestStop();                      // stop
                    return;                                     // exit
                } catch (Exception e) {
                    errs++;                                     // count error
                    add("error");                               // count error
                    String m = e.getClass().getSimpleName();    // name
                    System.out.println("p" + page + " #" + i + " ERR " + m); // log
                    record(d, "item " + (i + 1) + " page " + page, "error",
                        "script error " + m, null);             // record
                }
            }
            System.out.println("PAGE " + page + " cards=" + cards + " " + C); // log
        }
    }
}