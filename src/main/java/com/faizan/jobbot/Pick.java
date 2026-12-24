package com.faizan.jobbot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
public class Pick {
    static void sel(WebElement f, String a) {
        Select s = new Select(f);
        for (WebElement o : s.getOptions()) if (o.getText().trim().equalsIgnoreCase(a)) { s.selectByVisibleText(o.getText()); return; }
        for (WebElement o : s.getOptions()) if (o.getText().trim().toLowerCase().startsWith(a.toLowerCase() + " ")) { s.selectByVisibleText(o.getText()); return; }
        try { int v = Integer.parseInt(a.trim()); for (WebElement o : s.getOptions()) { java.util.regex.Matcher m = java.util.regex.Pattern.compile("([0-9]+) *- *([0-9]+)").matcher(o.getText().trim()); if (m.find() && v >= Integer.parseInt(m.group(1)) && v <= Integer.parseInt(m.group(2))) { s.selectByVisibleText(o.getText()); return; } } } catch (NumberFormatException e) { }
        throw new RuntimeException("no option");
    }
}
