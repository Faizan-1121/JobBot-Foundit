package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class Consent {
    static final String TICK = """
        var n = 0;
        var boxes = document.querySelectorAll("dialog input[type='checkbox']");
        for (var i = 0; i < boxes.length; i++) {
          var f = boxes[i];
          if (f.checked) { continue; }
          var best = f.parentElement;
          var p = f.parentElement;
          while (p && p.tagName !== 'DIALOG' && p.querySelectorAll("input[type='checkbox']").length === 1) { best = p; p = p.parentElement; }
          var ctx = (best.innerText || '').substring(0, 600).toLowerCase();
          if (ctx.indexOf('privacy notice') < 0 && ctx.indexOf('consent') < 0) { continue; }
          f.click();
          n++;
        }
        return n;
        """;

    static final String CHECKED = "var m=0;document.querySelectorAll(\"dialog input[type='checkbox']\").forEach(function(x){if(x.checked){m++;}});return m;";

    static int tick(WebDriver d, JavascriptExecutor js) throws Exception {
        long n = (Long) js.executeScript(TICK);
        Thread.sleep(800);
        long m = (Long) js.executeScript(CHECKED);
        System.out.println("CONSENT clicked=" + n + " checkedNow=" + m);
        return (int) n;
    }
}