package com.faizan.jobbot.li;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

public class Steps {
    static final String IND = "var d=document.querySelector('dialog[open]')||document.querySelector('dialog');var t=d.innerText||'';var i=t.indexOf(' pages');if(i<0){return 'none';}var n=String.fromCharCode(10);return t.substring(t.lastIndexOf(n,i-1)+1,i+6);";
    static final String ADDQ = "var d=document.querySelector('dialog[open]')||document.querySelector('dialog');return (d.innerText||'').indexOf('Additional Questions')>=0;";
    static final String NEXT = "dialog button[data-view-name='continue-unify'], dialog button[data-view-name='review-unify']";
    static final String EDIT = "dialog button[data-view-name='edit-section-unify']";
    static final String REMOVE = "dialog button[data-view-name='remove-section-unify']";
    static final String CONFIRM = "dialog button[data-view-name='confirm-remove-unify']";

    static boolean next(WebDriver d) throws Exception { return Nav.next(d); }
    static boolean nextOld(WebDriver d) throws Exception {
        List<WebElement> nb = d.findElements(By.cssSelector(NEXT));
        if (nb.isEmpty()) { return Pause.hold(); } if (false) { System.out.println("STOP: no primary button"); return false; }
        String bt = nb.get(0).getText().trim();
        System.out.println("PRIMARY BUTTON: " + bt);
        if (!(bt.equalsIgnoreCase("Next") || bt.equalsIgnoreCase("Review"))) {
            System.out.println("STOP: primary button is " + bt + " (submit is not built yet)");
            return false;
        }
        nb.get(0).click();
        Thread.sleep(2500);
        return true;
    }

    static boolean press(WebDriver d, String css) throws Exception {
        List<WebElement> l = d.findElements(By.cssSelector(css));
        System.out.println("CLICK " + css + " found=" + l.size());
        if (l.isEmpty()) return false;
        l.get(0).click();
        Thread.sleep(2500);
        return true;
    }

    static boolean workExp(WebDriver d, JavascriptExecutor js, String ind) throws Exception {
        if (!next(d)) return false;
        if (!((String) js.executeScript(IND)).equals(ind)) return true;
        if (!Wxp.editForm(d)) { Filler.fillPage(d, js); if (next(d) && !((String) js.executeScript(IND)).equals(ind)) return true; }
        System.out.println("WORKEXP did not advance, looking for the phantom entry");
        if (Wx.del(d, js)) { return next(d); } if (d.findElements(By.cssSelector(REMOVE)).isEmpty()) {
            List<WebElement> eb = d.findElements(By.cssSelector(EDIT));
            if (eb.isEmpty()) return false;
            eb.get(eb.size() - 1).click();
            Thread.sleep(2500);
        }
        String g = (String) js.executeScript(Js.GUARD);
        System.out.println("GUARD: " + g);
        if (!g.equals("OK")) return false;
        if (!press(d, REMOVE)) return false;
        if (!press(d, CONFIRM)) return false;
        return next(d);
    }

    static void fixEmail(WebDriver d) throws Exception {
        Answers.load();
        String want = Answers.s("email");
        for (WebElement s : d.findElements(By.cssSelector("dialog select"))) {
            Select sel = new Select(s);
            for (WebElement o : sel.getOptions()) {
                boolean match = o.getText().trim().equalsIgnoreCase(want);
                boolean already = sel.getFirstSelectedOption().getText().trim().equalsIgnoreCase(want);
                if (match && !already) {
                    sel.selectByVisibleText(o.getText());
                    System.out.println("EMAIL set to " + want);
                }
            }
        }
    }
}
