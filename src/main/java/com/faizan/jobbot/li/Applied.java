package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;

public class Applied {
    static final String S = "already_applied";
    static final String[] R = {S, "page shows Application submitted"};
    static final String JS = "return /application status\\s+application submitted/i.test(document.body.innerText || '');";

    static boolean is(JavascriptExecutor js) {
        return Boolean.TRUE.equals(js.executeScript(JS));
    }
}