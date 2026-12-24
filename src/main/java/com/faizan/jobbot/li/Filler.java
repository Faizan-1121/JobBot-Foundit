package com.faizan.jobbot.li;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.ArrayList;
import java.util.List;

public class Filler {
    static final String LABEL = """
        var f = arguments[0];
        var dlg = f.closest('dialog');
        var s = f.getAttribute('aria-label') || '';
        if (!s && f.id) { var l = dlg.querySelector('label[for="' + f.id + '"]'); if (l) { s = l.innerText; } }
        if (!s) { var c = f.closest('label'); if (c) { s = c.innerText; } }
        if (!s) {
          var p = f.parentElement;
          for (var u = 0; u < 4 && p && !s; u++) {
            var pl = p.querySelector('label');
            if (pl && pl.innerText) { s = pl.innerText; }
            p = p.parentElement;
          }
        }
        return s.split(String.fromCharCode(10)).join(' ').trim();
        """;

    static List<String> fillPage(WebDriver d, JavascriptExecutor js) throws Exception {
        List<String> unknown = new ArrayList<>();
        List<WebElement> fields = d.findElements(By.cssSelector("dialog input, dialog textarea, dialog select"));
        for (WebElement f : fields) {
            String tag = f.getTagName();
            String type = f.getAttribute("type") == null ? "" : f.getAttribute("type");
            if (type.equals("hidden") || type.equals("radio") || type.equals("checkbox") || type.equals("file")) continue;
            if (!f.isDisplayed()) continue;
            String label = (String) js.executeScript(LABEL, f);
            if (label.isEmpty()) { System.out.println("NOLABEL field type=" + type); continue; }
            String shown = label.substring(0, Math.min(50, label.length()));
            List<String> opts = new ArrayList<>();
            String cur;
            if (tag.equals("select")) {
                Select sel = new Select(f);
                for (WebElement o : sel.getOptions()) opts.add(o.getText().trim());
                cur = sel.getFirstSelectedOption().getText().trim();
                if (cur.toLowerCase().startsWith("select")) cur = "";
            } else {
                cur = f.getAttribute("value") == null ? "" : f.getAttribute("value").trim();
            }
            if ((label.toLowerCase().contains("phone") && !label.toLowerCase().contains("country code") && !label.toLowerCase().contains("extension")) && !tag.equals("select")) { Answers.load(); String ph = Answers.s("phone"); if (!cur.equals(ph)) { /* Mobile phone override */ Typer.set(d, js, f, ph); System.out.println("PHONE SET from profile"); } continue; }
            if (!cur.isEmpty() && ExpFix.redo(label, cur)) { cur = ""; } if (!cur.isEmpty()) { System.out.println("KEEP: " + shown + " = " + cur); continue; }
            String ml = f.getAttribute("maxlength");
            int maxLen = ml == null ? 200 : Integer.parseInt(ml);
            String a = Answers.answer(label, type, opts, maxLen); if ("0".equals(a)) System.out.println("ZERO ANSWER: " + label);
            if (a == null && !label.toLowerCase().contains("photo")) a = Memory.lookup(label); if (a == null) a = Smart.guess(label, type, opts);
            if (a == null && f.getAttribute("required") == null && !label.contains("*")) { System.out.println("OPTIONAL SKIP: " + shown); continue; } if (a == null) { System.out.println("UNKNOWN: " + shown); unknown.add(label + " ::: " + (opts.isEmpty() ? "input" : String.join(" / ", opts.subList(Math.min(1, opts.size()), opts.size())))); continue; }
            try {
                if (tag.equals("select")) { Pick.sel(f, a); }
                else if (!Typer.set(d, js, f, a)) { throw new RuntimeException(); }
                System.out.println("FILL: " + shown + " => " + a.substring(0, Math.min(40, a.length())));
            } catch (Exception e) {
                System.out.println("FAIL: " + shown + " => " + a.substring(0, Math.min(40, a.length())));
                System.out.println("FAILOPTS type=" + type + " opts=" + opts);
                unknown.add(label);
            }
        }
        System.out.println("UNKNOWN COUNT: " + unknown.size());
        return unknown;
    }
}