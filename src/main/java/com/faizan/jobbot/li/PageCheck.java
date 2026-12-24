package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;

public class PageCheck {
    static boolean sent(JavascriptExecutor js) {
        try {
            String pg = ((String) js.executeScript("return (document.body.innerText || '').toLowerCase();"));
            boolean ok = pg.contains("application was sent") || pg.contains("application sent") || pg.contains("application submitted");
            System.out.println("PAGE AFTER: sent=" + ok);
            return ok;
        } catch (Exception e) {
            return false;
        }
    }
}