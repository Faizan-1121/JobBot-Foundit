package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

public class Cover {
    static final String BOX = "div[class*='cookie-banner'],div[class*='cookieBanner']";
    static final String BTN = "div[class*='cookie-banner'] button,div[class*='cookieBanner'] button";
    static final String TOP = "var b=arguments[0];b.scrollIntoView({block:'center'});"
        + "var r=b.getBoundingClientRect();"
        + "var t=document.elementFromPoint(r.left+r.width/2,r.top+r.height/2);"
        + "if(!t)return 'none';if(t===b||b.contains(t))return 'FREE';"
        + "return t.tagName+'.'+String(t.className).substring(0,40);";
    static final String OPEN = "var s=document.querySelectorAll("
        + "'[role=dialog],[class*=modal],[class*=Modal]');"
        + "for(var i=0;i<s.length;i++){var r=s[i].getBoundingClientRect();"
        + "if(r.width>50&&r.height>50)return true;}return false;";
    static final String REMOVE = "var n=0;document.querySelectorAll(arguments[0])"
        + ".forEach(function(e){e.remove();n++;});return n;";

    static String top(WebDriver d, WebElement b) {
        return String.valueOf(((JavascriptExecutor) d).executeScript(TOP, b));
    }

    static boolean dialogOpen(WebDriver d) {
        return Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(OPEN));
    }

    static boolean closeDialog(WebDriver d) {
        for (int k = 0; k < 3 && dialogOpen(d); k++) {
            new Actions(d).sendKeys(Keys.ESCAPE).perform();
            Control.hold(1500);
        }
        return !dialogOpen(d);
    }

    static void clearBanner(WebDriver d) {
        try {
            for (WebElement b : d.findElements(By.cssSelector(BTN))) {
                if (!b.isDisplayed()) continue;
                String t = b.getText().trim().toLowerCase();
                if (t.matches("close|accept|accept all|ok|got it|agree|allow all")) {
                    b.click();
                    Control.hold(800);
                    break;
                }
            }
            Object n = ((JavascriptExecutor) d).executeScript(REMOVE, BOX);
            if (!"0".equals(String.valueOf(n))) System.out.println("COOKIE banner removed: " + n);
        } catch (Exception e) {
            System.out.println("Banner clear failed: " + e.getClass().getSimpleName());
        }
    }
}
