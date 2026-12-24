package com.faizan.jobbot.li;

import org.openqa.selenium.*;

public class WaitForm {
    static final String CONT = "var d=document.querySelector('dialog[open]')||document.querySelector('dialog');if(!d){return false;}var all=d.querySelectorAll('a,button,[role=button],span');for(var i=0;i<all.length;i++){var t=(all[i].innerText||'').trim().toLowerCase();if(t==='continue applying'){all[i].click();return true;}}return false;";

    static boolean ready(WebDriver d) {
        for (int i = 0; i < 20; i++) {
            try {
                Object c = ((JavascriptExecutor) d).executeScript(CONT);
                if (Boolean.TRUE.equals(c)) {
                    System.out.println("SAFETY POPUP: clicked Continue applying");
                    Thread.sleep(2000);
                }
                for (WebElement b : d.findElements(By.cssSelector("dialog button"))) {
                    String t = b.getText().trim().toLowerCase();
                    if (t.equals("next") || t.equals("review") || t.equals("submit application")) return true;
                }
                Thread.sleep(1000);
            } catch (Exception e) {
            }
        }
        return false;
    }
}