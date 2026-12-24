package com.faizan.jobbot;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import java.util.ArrayList;
import java.util.List;

public class Runner {
    static WebDriver open() {
        String b = Settings.browser == null ? "Chrome" : Settings.browser; // selected browser
        WebDriver d;                                            // driver
        if (b.equalsIgnoreCase("Firefox")) {                    // Firefox
            FirefoxOptions o = new FirefoxOptions();            // options
            o.addArguments("-profile", AppDir.chrome().getAbsolutePath()); // reuse profile dir
            if (Settings.headless) o.addArguments("-headless"); // headless
            d = new FirefoxDriver(o);                           // launch
        } else if (b.equalsIgnoreCase("Edge")) {                // Edge
            EdgeOptions o = new EdgeOptions();                  // options
            o.addArguments("--user-data-dir=" + AppDir.chrome().getAbsolutePath()); // profile dir
            o.addArguments("--remote-allow-origins=*");         // allow
            if (Settings.headless) {                            // headless
                o.addArguments("--window-position=-32000,0");   // hide
                o.addArguments("--window-size=1920,1080");      // size
                o.addArguments("--disable-renderer-backgrounding"); // keep alive
                o.addArguments("--disable-background-timer-throttling"); // keep alive
                o.addArguments("--disable-backgrounding-occluded-windows"); // keep alive
            }
            d = new EdgeDriver(o);                              // launch
        } else {                                                // Chrome default
            ChromeOptions o = new ChromeOptions();              // options
            o.addArguments("--user-data-dir=" + AppDir.chrome().getAbsolutePath()); // profile dir
            o.addArguments("--remote-allow-origins=*");         // allow
            if (Settings.headless) {                            // headless
                o.addArguments("--window-position=-32000,0");   // hide
                o.addArguments("--window-size=1920,1080");      // size
                o.addArguments("--disable-renderer-backgrounding"); // keep alive
                o.addArguments("--disable-background-timer-throttling"); // keep alive
                o.addArguments("--disable-backgrounding-occluded-windows"); // keep alive
            }
            d = new ChromeDriver(o);                            // launch
        }
        if (Settings.headless) {                                // hidden mode
            Control.hold(1500);                                 // wait
            Hide.run();                                         // hide window
        }
        return d;                                               // return driver
    }

    static int total(WebDriver d) {
        String s = d.getTitle().replace(",", "").replaceAll("\\D.*", ""); // parse total
        int cap = App.PAGES * 15;                               // max pages
        return s.isEmpty() ? cap : Math.min(Integer.parseInt(s), cap); // clamp
    }

    static String first(Exception e) {
        String m = String.valueOf(e.getMessage()).split("\n")[0]; // first line
        if (m.length() > 200) m = m.substring(0, 200);          // trim
        return e.getClass().getSimpleName() + ": " + m;         // format
    }

    static String guard(WebDriver d, List<String> before) throws Exception {
        List<String> after = AppliedList.read(d);               // after list
        List<String> extra = new ArrayList<>(after);            // copy
        extra.removeAll(before);                                // new items
        extra.removeAll(Judge.mine);                            // exclude own
        List<String> miss = new ArrayList<>(Judge.mine);        // own applied
        miss.removeAll(after);                                  // missing
        System.out.println("APPLIED LIST before=" + before.size() + " after=" + after.size()
            + " own=" + Judge.mine);                            // log
        String s = "SUMMARY " + Scan.C;                         // summary
        System.out.println(s);                                  // log
        if (!miss.isEmpty()) System.out.println("NOTE own apply not in list: " + miss); // note
        if (!extra.isEmpty()) {                                 // unexpected
            s += " | ALERT unexpected new applications: " + extra; // alert
            System.out.println("ALERT unexpected new applications: " + extra); // log
        }
        return s;                                               // return
    }

    static String work(WebDriver d) throws Exception {
        if (!Page.waitList(d)) {                                // wait list
            return Control.stopped() ? "Stopped before the list loaded"
                : "Failed: list not ready, title " + d.getTitle(); // fail
        }
        Control.sleep(2000);                                    // settle
        int total = total(d);                                   // total jobs
        System.out.println("BATCH total=" + total + " cap=" + Settings.cap
            + " live=" + Settings.live + " hidden=" + Settings.headless); // log
        System.out.println("KEYWORDS include=" + Keywords.included()
            + " exclude=" + Keywords.excluded());               // log
        Events.batchStart(total, Settings.cap, Settings.live);  // start event
        List<String> before = AppliedList.read(d);              // before list
        Scan.run(d, total);                                     // scan jobs
        return guard(d, before);                                // verify
    }

    static void batch(Runnable atEnd) {
        Control.reset();                                        // reset control
        Scan.reset();                                           // reset scan
        WebDriver d = null;                                     // driver
        String msg;                                             // result msg
        String url = Search.url();                              // search url
        try {
            if (url == null) {                                  // no keywords
                msg = "Failed: add at least one Include keyword"; // fail
            } else {
                d = open();                                     // launch
                d.get(url);                                     // open search
                Control.sleep(5000);                            // wait
                msg = work(d);                                  // process
            }
        } catch (Exception e) {
            msg = "Failed: " + first(e);                        // error
            System.out.println(msg);                            // log
        }
        Events.batchEnd(msg, Control.stopped());                // end event
        if (atEnd != null) atEnd.run();                         // callback
        if (d != null) {                                        // cleanup
            try { d.quit(); } catch (Exception ignore) { }      // quit
        }
    }
}