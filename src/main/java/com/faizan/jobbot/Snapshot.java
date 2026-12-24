package com.faizan.jobbot;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class Snapshot {
    static String capture(WebDriver d) {                        // capture compact page snapshot
        try {
            JavascriptExecutor js = (JavascriptExecutor) d;     // js helper
            Object v = js.executeScript(SCRIPT);                // run script
            return String.valueOf(v);                           // json string
        } catch (Exception e) {
            return "{\"error\":\"" + e.getClass().getSimpleName() + "\"}"; // error
        }
    }

    static final String SCRIPT =
        "var out={url:location.href,title:document.title,domain:location.hostname,"
        + "fields:[],buttons:[],flags:{}};"
        + "function css(e){if(e.id)return '#'+e.id;"
        + "var n=e.name?'[name=\"'+e.name+'\"]':'';"
        + "var t=e.tagName.toLowerCase();"
        + "var c=String(e.className||'').split(/\\s+/)[0];"
        + "return t+(n?n:'')+(c?'.'+c:'');}"
        + "var f=document.querySelectorAll('input,select,textarea');"
        + "var fc=0;"
        + "for(var i=0;i<f.length&&fc<40;i++){var e=f[i];var r=e.getBoundingClientRect();"
        + "if(r.width==0||r.height==0)continue;"
        + "if(e.type=='hidden')continue;"
        + "var label='';try{label=(e.labels&&e.labels[0]?e.labels[0].innerText:"
        + "(e.getAttribute('aria-label')||e.placeholder||e.name||''));}catch(x){}"
        + "label=String(label).replace(/\\s+/g,' ').trim();if(label.length>80)label=label.substring(0,80);"
        + "var opts=[];if(e.tagName=='SELECT'){for(var j=0;j<e.options.length&&j<12;j++)opts.push(e.options[j].text.trim());}"
        + "out.fields.push({sel:css(e),id:e.id||'',name:e.name||'',label:label,"
        + "type:e.type||e.tagName.toLowerCase(),required:!!e.required,options:opts});fc++;}"
        + "var b=document.querySelectorAll('button,a,input[type=submit],input[type=button]');"
        + "var bc=0;"
        + "for(var i=0;i<b.length&&bc<40;i++){var e=b[i];var r=e.getBoundingClientRect();"
        + "if(r.width==0||r.height==0)continue;"
        + "var txt=(e.innerText||e.value||'').replace(/\\s+/g,' ').trim();"
        + "if(txt.length==0)continue;if(txt.length>50)txt=txt.substring(0,50);"
        + "out.buttons.push({sel:css(e),text:txt,type:(e.tagName=='A'?'link':'button')});bc++;}"
        + "out.flags.password=document.querySelectorAll('input[type=password]').length>0;"
        + "out.flags.captcha=document.querySelectorAll('iframe[src*=captcha],[class*=captcha],[id*=captcha]').length>0;"
        + "out.flags.file=document.querySelectorAll('input[type=file]').length>0;"
        + "out.flags.iframe=document.querySelectorAll('iframe').length;"
        + "return JSON.stringify(out);";
}