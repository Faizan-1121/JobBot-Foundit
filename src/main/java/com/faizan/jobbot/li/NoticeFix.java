package com.faizan.jobbot.li;

import org.openqa.selenium.*;

public class NoticeFix {
    static final String BAD = "var f=arguments[0];var p=f;for(var i=0;i<3&&p;i++){p=p.parentElement;if(!p){break;}var all=p.querySelectorAll('*');for(var k=0;k<all.length;k++){var e=all[k];if(e.children.length===0&&(e.textContent||'').trim()==='Invalid input'&&e.getClientRects().length>0){return true;}}}return false;";

    static void run(WebDriver d, JavascriptExecutor js) throws Exception {
        Answers.load();
        String txt = Answers.s("noticePeriodText");
        String days = Answers.s("noticePeriodDays");
        Thread.sleep(800);
        for (WebElement f : d.findElements(By.cssSelector("dialog input[type=text]"))) {
            try {
                String v = f.getAttribute("value");
                if (v == null || !v.equals(txt)) continue;
                boolean bad = Boolean.TRUE.equals(js.executeScript(BAD, f));
                System.out.println("NOTICE CHECK invalid=" + bad);
                if (bad) {
                    Typer.set(d, js, f, days);
                    System.out.println("NOTICE SET to days");
                }
            } catch (StaleElementReferenceException e) {
                System.out.println("NOTICE CHECK stale");
            }
        }
    }
}