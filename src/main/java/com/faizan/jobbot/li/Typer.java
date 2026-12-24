package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class Typer {
    static final String SET = """
        var el = arguments[0];
        var val = arguments[1];
        var proto = el.tagName === 'TEXTAREA' ? window.HTMLTextAreaElement.prototype : window.HTMLInputElement.prototype;
        var setter = Object.getOwnPropertyDescriptor(proto, 'value').set;
        el.focus();
        setter.call(el, val);
        el.dispatchEvent(new Event('input', { bubbles: true }));
        el.dispatchEvent(new Event('change', { bubbles: true }));
        el.blur();
        return el.value;
        """;

    static boolean set(WebDriver d, JavascriptExecutor js, WebElement f, String text) throws Exception {
        for (int i = 1; i <= 3; i++) {
            String got = (String) js.executeScript(SET, f, text);
            Thread.sleep(300);
            String now = f.getAttribute("value");
            if (text.equals(got) && text.equals(now)) return true;
            System.out.println("RETRY " + i + ": value mismatch");
        }
        return false;
    }
}