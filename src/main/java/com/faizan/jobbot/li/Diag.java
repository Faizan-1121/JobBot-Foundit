package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;

public class Diag {
    static final String BTNS = """
        var nl = String.fromCharCode(10);
        var d = document.querySelector('dialog[open]') || document.querySelector('dialog');
        var o = [];
        d.querySelectorAll('button,a,[role=button]').forEach(function(b, i) {
          var t = (b.innerText || '').split(nl).join(' ').trim().substring(0, 40);
          var a = (b.getAttribute('aria-label') || '').substring(0, 70);
          o.push('B' + (i + 1) + ' ' + b.tagName + ' text=' + t + ' aria=' + a + ' vis=' + (b.offsetParent !== null));
        });
        return o.join(nl);
        """;

    static String all(JavascriptExecutor js) {
        return "DIAG BUTTONS:\n" + js.executeScript(BTNS) + "\nDIAG PAGE:\n" + js.executeScript(Js2.READ);
    }
}