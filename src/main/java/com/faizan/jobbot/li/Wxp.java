package com.faizan.jobbot.li;
import org.openqa.selenium.*;
public class Wxp {
    static boolean editForm(WebDriver d) {
        for (WebElement e : d.findElements(By.cssSelector("dialog"))) if (e.getText().contains("Your title")) return true;
        return false;
    }
}
