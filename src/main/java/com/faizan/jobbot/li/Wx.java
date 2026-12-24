package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class Wx {
    static boolean del(WebDriver d, JavascriptExecutor js) throws Exception {
        String g = (String) js.executeScript(Js.GUARD);
        System.out.println("WX GUARD: " + g);
        if (!g.equals("OK")) {
            System.out.println(Diag.all(js));
            return false;
        }
        Boolean clicked = (Boolean) js.executeScript(Edu.CLICK, "delete experience");
        if (!clicked) { System.out.println("WX: no Delete experience button"); return false; }
        Thread.sleep(2500);
        String c = (String) js.executeScript(Edu.CONFIRM_TEXT);
        System.out.println("WX CONFIRM: " + c);
        if (!c.toLowerCase().contains("will not affect your linkedin profile")) {
            js.executeScript(Edu.CONFIRM_CLICK, "cancel");
            System.out.println("WX: confirm text did not say the profile is unaffected, cancelled");
            return false;
        }
        js.executeScript(Edu.CONFIRM_CLICK, "remove");
        Thread.sleep(2500);
        return true;
    }
}