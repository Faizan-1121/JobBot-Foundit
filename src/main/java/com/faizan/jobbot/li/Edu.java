package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class Edu {
    static final String CHECK = """
        var dlg = document.querySelector('dialog[open]') || document.querySelector('dialog');
        if (!dlg) { return 'NO DIALOG'; }
        var t = (dlg.innerText || '').toLowerCase();
        if (t.indexOf('delete education') < 0) { return 'NOT EDUCATION EDIT'; }
        var sels = Array.from(dlg.querySelectorAll('select')).filter(function(s) { return s.options.length > 0 && (s.options[0].text || '').trim().toLowerCase() === 'select an option'; });
        if (sels.length !== 2) { return 'GUARD FAIL: select-an-option selects=' + sels.length; }
        for (var i = 0; i < sels.length; i++) { if (sels[i].selectedIndex !== 0) { return 'GUARD FAIL: a select is already set'; } }
        return 'OK';
        """;

    static final String CLICK = """
        var dlg = document.querySelector('dialog[open]') || document.querySelector('dialog');
        var bs = dlg.querySelectorAll('button');
        for (var i = 0; i < bs.length; i++) {
          if ((bs[i].innerText || '').trim().toLowerCase() === arguments[0]) { bs[i].click(); return true; }
        }
        return false;
        """;

    static final String CONFIRM_TEXT = """
        var ds = document.querySelectorAll('dialog');
        for (var i = 0; i < ds.length; i++) {
          var t = ds[i].innerText || '';
          if (t.toLowerCase().indexOf('remove from your application') >= 0) { return t.split(String.fromCharCode(10)).join(' | '); }
        }
        return '';
        """;

    static final String CONFIRM_CLICK = """
        var ds = document.querySelectorAll('dialog');
        for (var i = 0; i < ds.length; i++) {
          if ((ds[i].innerText || '').toLowerCase().indexOf('remove from your application') < 0) { continue; }
          var bs = ds[i].querySelectorAll('button');
          for (var j = 0; j < bs.length; j++) {
            if ((bs[j].innerText || '').trim().toLowerCase() === arguments[0]) { bs[j].click(); return true; }
          }
        }
        return false;
        """;

    static boolean fix(WebDriver d, JavascriptExecutor js) throws Exception {
        String g = (String) js.executeScript(EduG.CHECK);
        System.out.println("EDU GUARD: " + g);
        if (!g.equals("OK")) return false;
        Boolean clicked = (Boolean) js.executeScript(CLICK, "delete education");
        if (!clicked) { System.out.println("EDU: no Delete education button"); return false; }
        Thread.sleep(2500);
        String c = (String) js.executeScript(CONFIRM_TEXT);
        System.out.println("EDU CONFIRM: " + c);
        if (!c.toLowerCase().contains("will not affect your linkedin profile")) {
            js.executeScript(CONFIRM_CLICK, "cancel");
            System.out.println("EDU: confirm text did not say the profile is unaffected, cancelled");
            return false;
        }
        js.executeScript(CONFIRM_CLICK, "remove");
        Thread.sleep(2500);
        return Steps.next(d);
    }
}