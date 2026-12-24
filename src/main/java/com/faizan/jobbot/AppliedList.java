package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import java.util.ArrayList;
import java.util.List;

public class AppliedList {
    static List<String> read(WebDriver d) throws Exception {
        String home = d.getWindowHandle();
        d.switchTo().newWindow(WindowType.TAB);
        List<String> out = new ArrayList<>();
        try {
            d.get("https://www.foundit.in/seeker/dashboard");
            Thread.sleep(8000);
            By tab = By.xpath("//a[normalize-space()='Applied jobs']"
                + " | //span[normalize-space()='Applied jobs']");
            List<WebElement> tabs = d.findElements(tab);
            if (tabs.isEmpty()) {
                out.add("TAB NOT FOUND");
            } else {
                ((JavascriptExecutor) d).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", tabs.get(0));
                Thread.sleep(500);
                tabs.get(0).click();
                Thread.sleep(6000);
                for (WebElement a : d.findElements(By.cssSelector("a[href*='/job/']"))) {
                    String t = a.getText().trim();
                    if (t.isEmpty()) continue;
                    out.add(t.split("\n")[0].trim());
                }
            }
        } finally {
            d.close();
            d.switchTo().window(home);
        }
        return out;
    }
}