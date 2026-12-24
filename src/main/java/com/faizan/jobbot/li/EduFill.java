package com.faizan.jobbot.li;

import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

public class EduFill {
    static boolean skip = false;
    static boolean pick(WebElement s, String key) {
        Select sel = new Select(s);
        for (WebElement o : sel.getOptions()) {
            if (o.getText().trim().equalsIgnoreCase(key)) { sel.selectByVisibleText(o.getText()); return true; }
        }
        for (WebElement o : sel.getOptions()) {
            if (o.getText().toLowerCase().contains(key.toLowerCase())) { sel.selectByVisibleText(o.getText()); return true; }
        }
        return false;
    }

    static boolean pickAny(WebElement s, String[] keys) {
        for (String k : keys) if (pick(s, k)) return true;
        return false;
    }

    static String sel(WebElement s) {
        return new Select(s).getFirstSelectedOption().getText().trim();
    }

    static boolean run(WebDriver d, JavascriptExecutor js) throws Exception { skip = false;
        WebElement school = null, degree = null;
        String years = "";
        for (WebElement s : d.findElements(By.cssSelector("dialog select"))) {
            String l = (String) js.executeScript(Filler.LABEL, s);
            if (l.startsWith("School")) school = s;
            else if (l.startsWith("Degree")) degree = s;
            else years += sel(s) + " ";
        }
        if (school == null || degree == null) { System.out.println("EDUFILL: fields not found"); return false; }
        boolean diploma = years.contains("2014") && years.contains("2017") && !years.contains("2020");
        boolean be = years.contains("2017") && years.contains("2020");
        System.out.println("EDUFILL: years=" + years.trim() + " diploma=" + diploma + " be=" + be);
        boolean ok;
        if (diploma) {
            ok = pickAny(degree, new String[]{"Diploma", "Technical diploma", "Associate", "Other"}) && pick(school, "Paavai");
        } else if (be) {
            ok = pick(degree, "Bachelor's Degree") && pick(school, "Sathyabama");
        } else {
            System.out.println("EDUFILL: unknown entry, skipped");
            return false;
        }
        if (!ok) { skip = true; System.out.println("EDUFILL: option not found"); return false; }
        List<WebElement> save = d.findElements(By.xpath("//dialog//button[normalize-space()='Save']"));
        if (save.isEmpty()) { System.out.println("EDUFILL: no Save button"); return false; }
        save.get(0).click();
        Thread.sleep(2500);
        System.out.println("EDUFILL: saved");
        return Steps.next(d);
    }
}