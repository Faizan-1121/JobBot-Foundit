package com.faizan.jobbot.li;
import org.openqa.selenium.JavascriptExecutor;
public class RadioDiag {
    static final String JS = "var o=[];var d=document.querySelector('dialog[open]')||document.querySelector('dialog');d.querySelectorAll('input[type=radio]').forEach(function(r,i){var l=r.id?d.querySelector('label[for=\"'+r.id+'\"]'):null;var fs=r.closest('fieldset');var lg=fs?fs.querySelector('legend'):null;o.push('R'+i+' name='+r.name+' val='+r.value+' optlabel='+(l?l.innerText:'')+' legend='+(lg?lg.innerText.substring(0,60):'')+' checked='+r.checked);});return o.join(String.fromCharCode(10));";
    static void print(JavascriptExecutor js) {
        System.out.println("RADIO DIAG:");
        System.out.println(js.executeScript(JS));
    }
}
