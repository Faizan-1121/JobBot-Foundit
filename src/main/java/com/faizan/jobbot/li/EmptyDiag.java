package com.faizan.jobbot.li;

import org.openqa.selenium.JavascriptExecutor;

public class EmptyDiag {
    static void print(JavascriptExecutor js) {
        try {
            Object o = js.executeScript("var d=document.querySelector('dialog[open]')||document.querySelector('dialog');var n=String.fromCharCode(10);var a=d?(d.innerText||'').split(n).join(' | ').substring(0,300):'NO DIALOG';var b=(document.body.innerText||'').split(n).join(' | ').substring(0,300);return 'DIALOG: '+a+n+'BODY: '+b;");
            System.out.println("EMPTY DIAG " + o);
        } catch (Exception e) {
            System.out.println("EMPTY DIAG failed");
        }
    }
}