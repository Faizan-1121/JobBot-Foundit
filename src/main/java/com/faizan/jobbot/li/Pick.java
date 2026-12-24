package com.faizan.jobbot.li;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Pick {
    static void sel(WebElement f, String a) {
        Select s = new Select(f);
        String k = a.trim();
        for (WebElement o : s.getOptions()) {
            if (o.getText().trim().equalsIgnoreCase(k)) { s.selectByVisibleText(o.getText()); return; }
        }
        for (WebElement o : s.getOptions()) {
            if (o.getText().trim().toLowerCase().startsWith(k.toLowerCase() + " ")) { s.selectByVisibleText(o.getText()); return; }
        }
        Integer v = null;
        try { v = Integer.valueOf(k); } catch (NumberFormatException e) { }
        if (v != null) {
            Pattern range = Pattern.compile("([0-9]+) *(-|to) *([0-9]+)");
            Pattern less = Pattern.compile("(less than|under|below) *([0-9]+)");
            for (WebElement o : s.getOptions()) {
                String t = o.getText().trim().toLowerCase();
                Matcher m = range.matcher(t);
                if (m.find() && v >= Integer.parseInt(m.group(1)) && v <= Integer.parseInt(m.group(3))) { s.selectByVisibleText(o.getText()); return; }
                Matcher l = less.matcher(t);
                if (l.find() && v < Integer.parseInt(l.group(2))) { s.selectByVisibleText(o.getText()); return; }
            }
        } else if (k.length() > 2) {
            String kl = k.toLowerCase();
            for (WebElement o : s.getOptions()) {
                if (o.getText().toLowerCase().contains(kl)) { s.selectByVisibleText(o.getText()); return; }
            }
            for (WebElement o : s.getOptions()) {
                String t = o.getText().trim().toLowerCase();
                if (t.length() > 2 && !t.startsWith("select") && kl.contains(t)) { s.selectByVisibleText(o.getText()); return; }
            }
        }
        throw new RuntimeException("no option");
    }
}