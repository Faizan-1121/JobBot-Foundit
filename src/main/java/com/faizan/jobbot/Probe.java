package com.faizan.jobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Probe {
    static final String COVER = "var b=arguments[0];b.scrollIntoView({block:'center'});"
        + "var r=b.getBoundingClientRect();"
        + "var t=document.elementFromPoint(r.left+r.width/2,r.top+r.height/2);"
        + "if(!t)return 'none';if(t===b||b.contains(t))return 'FREE';"
        + "return t.tagName+'.'+String(t.className).substring(0,40);";
    static final String FORM = "var root=document.querySelector("
        + "'[role=dialog],[class*=modal],[class*=Modal]');var out=[];"
        + "out.push('ROOT '+(root?'dialog':'page'));root=root||document;"
        + "var els=root.querySelectorAll('input,select,textarea,[role=radio]');"
        + "for(var i=0;i<els.length&&out.length<40;i++){var e=els[i];"
        + "var r=e.getBoundingClientRect();if(r.width==0&&r.height==0)continue;"
        + "if(e.type=='hidden')continue;var lb=e.getAttribute('aria-label')||e.placeholder||'';"
        + "if(!lb){var l=e.closest('label');if(l)lb=l.innerText;}"
        + "if(!lb&&e.parentElement)lb=e.parentElement.innerText||'';"
        + "out.push('FIELD '+e.tagName+'/'+(e.type||'')+' req='"
        + "+(e.required||e.getAttribute('aria-required')=='true')+' | '"
        + "+lb.replace(/\\s+/g,' ').substring(0,70));}"
        + "var bs=root.querySelectorAll('button,a[role=button]');var n=0;"
        + "for(var j=0;j<bs.length&&n<15;j++){var b=bs[j];var r2=b.getBoundingClientRect();"
        + "if(r2.width==0&&r2.height==0)continue;n++;"
        + "out.push('BTN '+b.innerText.replace(/\\s+/g,' ').substring(0,40));}"
        + "var t=document.body.innerText.toLowerCase();"
        + "var f=['applied successfully','application submitted','successfully applied',"
        + "'already applied','thank you','sign in'];"
        + "for(var k=0;k<f.length;k++)out.push('TEXT '+f[k]+'='+(t.indexOf(f[k])>=0));"
        + "return out;";

    static void apply(WebDriver d) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) d;
        List<WebElement> vis = new ArrayList<>();
        for (WebElement b : d.findElements(By.xpath("//button[normalize-space()='Quick Apply']"))) {
            if (b.isDisplayed()) vis.add(b);
        }
        System.out.println("COUNT visible Quick Apply = " + vis.size());
        if (vis.size() != 1) { System.out.println("NOT EXACTLY ONE, no click"); return; }
        String c = String.valueOf(js.executeScript(COVER, vis.get(0)));
        System.out.println("TOP element = " + c);
        if (!c.equals("FREE")) { System.out.println("COVERED, no click"); return; }
        js.executeScript("arguments[0].style.outline='3px solid red';", vis.get(0));
        Set<String> before = d.getWindowHandles();
        System.out.println("CLICKING Quick Apply once");
        vis.get(0).click();
        Thread.sleep(6000);
        Set<String> after = d.getWindowHandles();
        System.out.println("TABS before=" + before.size() + " after=" + after.size());
        for (String h : after) if (!before.contains(h)) d.switchTo().window(h);
        System.out.println("AFTER URL: " + d.getCurrentUrl().split("\\?")[0]);
        System.out.println("AFTER TITLE: " + d.getTitle());
        for (Object s : (List<?>) js.executeScript(FORM)) System.out.println(s);
    }
}