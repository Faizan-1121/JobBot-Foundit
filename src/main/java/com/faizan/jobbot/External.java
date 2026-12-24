package com.faizan.jobbot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class External {
    static final List<String> LOG = new ArrayList<>();          // log lines

    static void run(WebDriver d, int page, int i, String title) {
        if (!Settings.aiFill) { phase0(d, page, i, title); return; } // fallback capture
        try {
            WebElement apply = findApplyNow(d);                 // apply button
            if (apply == null) { System.out.println("EXT no apply now"); return; } // none
            String parent = d.getWindowHandle();                // main handle
            Set<String> before = d.getWindowHandles();          // before click
            jsClick(d, apply);                                  // robust click
            Control.hold(3000);                                 // wait
            Set<String> after = d.getWindowHandles();           // after click
            boolean newTab = after.size() > before.size();      // new tab
            String handle = parent;                             // active handle
            if (newTab) {
                for (String h : after) if (!before.contains(h)) handle = h; // new handle
                d.switchTo().window(handle);                    // switch
                Control.hold(1500);                             // settle
            }
            String result = navigate(d, title);                 // AI loop
            System.out.println("EXT " + title + " => " + result); // log result
            if (newTab) {
                try { d.close(); } catch (Exception ignore) { } // close tab
                d.switchTo().window(parent);                    // back
            } else {
                d.navigate().back();                            // back
                Control.hold(1500);                             // settle
            }
        } catch (org.openqa.selenium.NoSuchSessionException e) {
            System.out.println("EXT SESSION LOST");             // session lost
            Control.requestStop();                              // stop batch
        } catch (Exception e) {
            System.out.println("EXT ERROR " + e.getClass().getSimpleName()); // log
        }
    }

    static String navigate(WebDriver d, String title) {
        for (int step = 0; step < 15; step++) {                 // action loop
            if (Control.stopped()) return "stopped";            // stop check
            if (gate(d)) return "blocked";                      // gate check
            if (d.getCurrentUrl().contains("linkedin.com/jobs")) { // LinkedIn landing page
                String li = com.faizan.jobbot.li.LiApply.run(d, title, Settings.live); // LinkedIn logic
                if (!li.equals("external")) return li;          // finished on LinkedIn
                continue;                                       // company site, AI continues
            }
            String snap = Snapshot.capture(d);                  // snapshot
            String reply = Gemini.ask(Gemini.prompt() + facts(), snap);   // ask AI
            if (reply == null) return "ai_failed";              // ai failure
            System.out.println("AI " + reply);                  // log reply
            JsonObject action = firstAction(reply);             // first action
            if (action == null) return "no_action";             // no action
            String type = str(action, "type");                  // action type
            if ("blocked".equals(type)) return "blocked";       // gate action
            if ("submit".equals(type)) {                        // submit action
                if (!Settings.live) return "would_apply";       // dry run stops
                if (clickSubmit(d, action)) {                   // click submit
                    Control.hold(2500);                         // wait
                    return "applied";                           // confirmed
                }
                return "submit_failed";                         // failed
            }
            Set<String> known = d.getWindowHandles();           // tabs before
            execute(d, action);                                 // execute action
            Control.hold(1500);                                 // settle
            for (String h : d.getWindowHandles()) if (!known.contains(h)) d.switchTo().window(h); // follow new tab
        }
        return "max_steps";                                     // loop cap
    }

    static String facts() {                                     // candidate data for AI
        try {
            String profile = Files.readString(new File(AppDir.root(), "profile.json").toPath(), StandardCharsets.UTF_8); // read profile
            File[] pdfs = AppDir.resumeDir().listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf")); // find resume
            String resume = pdfs == null || pdfs.length == 0 ? "" : pdfs[0].getAbsolutePath(); // resume path
            return "\nUse ONLY these candidate facts, never guess. CANDIDATE_PROFILE_JSON:\n" + profile // profile facts
                + "\nRESUME_FILE_PATH (value for upload): " + resume; // upload path
        } catch (Exception e) {
            System.out.println("PROFILE ERR " + e.getClass().getSimpleName()); // log
            return "";                                          // no facts
        }
    }

    static boolean gate(WebDriver d) {
        try {
            String url = d.getCurrentUrl().toLowerCase();       // url
            if (url.contains("login") || url.contains("signin") || url.contains("/auth")) return true; // login
            if (!d.findElements(By.cssSelector("input[type=password]")).isEmpty()) return true; // password
            if (!d.findElements(By.cssSelector("iframe[src*=captcha],[class*=captcha],[id*=captcha]")).isEmpty()) return true; // captcha
            return false;                                       // clear
        } catch (Exception e) {
            return true;                                        // safe
        }
    }

    static JsonObject firstAction(String reply) {
        try {
            JsonObject root = JsonParser.parseString(reply).getAsJsonObject(); // parse
            JsonArray arr = root.getAsJsonArray("actions");     // actions
            if (arr == null || arr.size() == 0) return null;   // none
            return arr.get(0).getAsJsonObject();                // first action
        } catch (Exception e) {
            System.out.println("AI PARSE ERR " + e.getClass().getSimpleName()); // log
            return null;                                        // fail
        }
    }

    static void execute(WebDriver d, JsonObject action) {
        try {
            String type = str(action, "type");                  // type
            String sel = str(action, "selector");               // selector
            String value = str(action, "value");                // value
            if (sel == null || sel.isEmpty()) return;           // no target
            List<WebElement> list = d.findElements(By.cssSelector(sel)); // all matches
            WebElement el = null;                               // target
            for (WebElement e : list) {                         // pick visible
                try {
                    if (e.isDisplayed()) { el = e; break; }     // first visible
                } catch (Exception ignored) { }                 // ignore
            }
            if (el == null && !list.isEmpty()) el = list.get(0); // fallback first
            if (el == null) { System.out.println("ACTION NO ELEMENT " + sel); return; } // none
            scrollTo(d, el);                                    // scroll into view
            highlight(d, el);                                   // outline
            if ("click".equals(type)) {                         // click action
                if (!Settings.live && risky(el)) System.out.println("DRY BLOCKED click " + sel); // block submit
                else jsClick(d, el);                            // safe click
            }
            else if ("select".equals(type)) {                   // dropdown action
                new org.openqa.selenium.support.ui.Select(el).selectByVisibleText(value); // pick option
            }
            else if ("type".equals(type)) {
                try { el.clear(); } catch (Exception ignored) { } // clear
                el.sendKeys(value == null ? "" : Settings.live ? value : value.replaceAll("[\\r\\n]", " ")); // no Enter in dry run
            } else if ("upload".equals(type)) {
                el.sendKeys(value == null ? "" : value);        // upload
            } else if ("wait".equals(type)) Control.hold(2000); // wait
        } catch (Exception e) {
            System.out.println("ACTION ERR " + e.getClass().getSimpleName()); // log
        }
    }

    static boolean risky(WebElement e) {                        // submit check
        String s = (e.getText() + " " + e.getAttribute("value") + " " + e.getAttribute("aria-label")).toLowerCase(); // labels
        return s.matches("(?s).*\\b(submit|apply|send|finish|confirm)\\b.*"); // risky words
    }

    static boolean clickSubmit(WebDriver d, JsonObject action) {
        try {
            String sel = str(action, "selector");               // selector
            if (sel == null || sel.isEmpty()) return false;     // none
            List<WebElement> list = d.findElements(By.cssSelector(sel)); // matches
            WebElement el = null;                               // target
            for (WebElement e : list) {                         // visible pick
                try { if (e.isDisplayed()) { el = e; break; } } catch (Exception ignored) { } // pick
            }
            if (el == null && !list.isEmpty()) el = list.get(0); // fallback
            if (el == null) return false;                       // none
            scrollTo(d, el);                                    // scroll
            highlight(d, el);                                   // outline
            jsClick(d, el);                                     // click
            return true;                                        // clicked
        } catch (Exception e) {
            System.out.println("SUBMIT ERR " + e.getClass().getSimpleName()); // log
            return false;                                       // failed
        }
    }

    static void jsClick(WebDriver d, WebElement el) {
        try {
            ((JavascriptExecutor) d).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", el); // scroll
            Control.hold(300);                                  // settle
            try {
                el.click();                                     // native click
            } catch (Exception e) {
                ((JavascriptExecutor) d).executeScript("arguments[0].click();", el); // js click fallback
            }
        } catch (Exception e) {
            try { ((JavascriptExecutor) d).executeScript("arguments[0].click();", el); } catch (Exception ignored) { } // js
        }
    }

    static void scrollTo(WebDriver d, WebElement el) {
        try {
            ((JavascriptExecutor) d).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", el); // scroll
            Control.hold(250);                                  // settle
        } catch (Exception ignored) { }                         // ignore
    }

    static void highlight(WebDriver d, WebElement el) {
        try {
            ((JavascriptExecutor) d).executeScript(
                "arguments[0].style.outline='3px solid #2f6df6';", el); // outline
        } catch (Exception ignored) { }                         // ignore
    }

    static String str(JsonObject o, String key) {
        try {
            JsonElement e = o.get(key);                         // get field
            return e == null || e.isJsonNull() ? null : e.getAsString(); // value
        } catch (Exception ex) {
            return null;                                        // invalid
        }
    }

    static void phase0(WebDriver d, int page, int i, String title) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) d;     // js helper
            String parent = d.getWindowHandle();                // current handle
            Set<String> before = d.getWindowHandles();          // before click
            List<WebElement> titles = d.findElements(Page.TITLE); // titles
            if (i >= titles.size()) return;                     // gone
            WebElement titleEl = titles.get(i);                 // title element
            String company = companyOf(js);                     // company
            String cardHtml = String.valueOf(js.executeScript(
                "var e=arguments[0].closest('[class*=srpResultCardContainer]');" +
                "return e?e.outerHTML:arguments[0].outerHTML;", titleEl)); // card DOM
            String cardAttrs = String.valueOf(js.executeScript(
                "var e=arguments[0].closest('[class*=srpResultCardContainer]');" +
                "if(!e)return '';" +
                "var o=[];for(var a of e.attributes)o.push(a.name+'='+a.value);" +
                "var links=e.querySelectorAll('a[href]');" +
                "for(var l of links)o.push('LINK:'+l.getAttribute('href'));" +
                "return o.join(' | ');", titleEl));             // attrs
            File cardFile = new File(AppDir.phase0(), "card-" + page + "-" + i + ".txt"); // dump
            Files.write(cardFile.toPath(),
                ("ATTRS: " + cardAttrs + "\n\nHTML:\n" + cardHtml).getBytes(StandardCharsets.UTF_8)); // write
            WebElement apply = findApplyNow(d);                 // apply button
            String cardUrl = d.getCurrentUrl();                 // foundit url
            if (apply == null) {
                log("p" + page + "#" + i + " | " + title + " | NO APPLY NOW FOUND"); // missing
                return;                                         // done
            }
            jsClick(d, apply);                                  // robust click
            Control.hold(3500);                                 // wait
            Set<String> after = d.getWindowHandles();           // after
            String landedUrl = d.getCurrentUrl();               // landed url
            String handle = parent;                             // active
            boolean newTab = after.size() > before.size();      // new tab
            if (newTab) {
                for (String h : after) if (!before.contains(h)) handle = h; // new handle
                d.switchTo().window(handle);                    // switch
                Control.hold(1500);                             // settle
                landedUrl = d.getCurrentUrl();                  // url
            }
            String dom = String.valueOf(js.executeScript("return document.documentElement.outerHTML;")); // dom
            String domain = domainOf(landedUrl);                // domain
            String login = detectLogin(d);                      // login
            String captcha = detectCaptcha(d);                  // captcha
            String file = "phase0-" + page + "-" + i + ".txt";  // filename
            StringBuilder sb = new StringBuilder();             // content
            sb.append("TITLE: ").append(title).append('\n');    // title
            sb.append("COMPANY: ").append(company).append('\n');// company
            sb.append("FOUNDIT_URL: ").append(cardUrl).append('\n'); // foundit url
            sb.append("LANDED_URL: ").append(landedUrl).append('\n'); // landed
            sb.append("DOMAIN: ").append(domain).append('\n');  // domain
            sb.append("NEW_TAB: ").append(newTab).append('\n'); // new tab
            sb.append("LOGIN: ").append(login).append('\n');    // login
            sb.append("CAPTCHA: ").append(captcha).append('\n');// captcha
            sb.append("HANDLES_BEFORE: ").append(before.size()).append('\n'); // before
            sb.append("HANDLES_AFTER: ").append(after.size()).append('\n'); // after
            sb.append("DOM_LENGTH: ").append(dom.length()).append('\n'); // dom length
            sb.append("--- DOM ---\n").append(dom);             // dom
            File out = new File(AppDir.phase0(), file);         // file
            Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8)); // write
            Shot.take(d, "phase0-" + page + "-" + i);           // screenshot
            String line = "PHASE0 p" + page + "#" + i + " | " + title + " | " + domain
                + " | newTab=" + newTab + " | login=" + login + " | captcha=" + captcha; // line
            System.out.println(line);                           // log
            log(line);                                          // buffer
            if (newTab) {                                       // close tab
                d.close();                                      // close
                d.switchTo().window(parent);                    // back
            } else {
                d.navigate().back();                            // back
                Control.hold(1500);                             // settle
            }
        } catch (Exception e) {
            String line = "PHASE0 ERROR p" + page + "#" + i + " | " + e.getClass().getSimpleName(); // error
            System.out.println(line);                           // log
            log(line);                                          // buffer
        }
    }

    static WebElement findApplyNow(WebDriver d) {
        List<WebElement> btns = d.findElements(By.xpath(
            "//button[contains(normalize-space(.),'Apply Now')]")); // apply now buttons
        for (WebElement b : btns) {                             // iterate
            try {
                if (b.isDisplayed() && b.isEnabled()) return b; // first visible
            } catch (Exception ignored) { }                     // ignore
        }
        return null;                                            // none
    }

    static String companyOf(JavascriptExecutor js) {
        try {
            Object v = js.executeScript(
                "var e=document.querySelector('[class*=companyName], [class*=company]');"
                + "return e?e.innerText.trim():'';");            // company
            return String.valueOf(v).replace("\n", " ");        // clean
        } catch (Exception e) {
            return "";                                          // empty
        }
    }

    static String domainOf(String url) {
        try {
            return new java.net.URI(url).getHost();             // host
        } catch (Exception e) {
            return "";                                          // empty
        }
    }

    static String detectLogin(WebDriver d) {
        try {
            String url = d.getCurrentUrl().toLowerCase();       // url
            String txt = d.getTitle().toLowerCase();            // title
            if (url.contains("login") || url.contains("signin") || url.contains("auth")) return "url"; // login
            if (txt.contains("login") || txt.contains("sign in")) return "title"; // title login
            int pass = d.findElements(By.cssSelector("input[type='password']")).size(); // password
            return pass > 0 ? "password_field" : "none";        // field
        } catch (Exception e) {
            return "unknown";                                   // unknown
        }
    }

    static String detectCaptcha(WebDriver d) {
        try {
            int c = d.findElements(By.cssSelector(
                "iframe[src*='captcha'], [class*='captcha'], [id*='captcha']")).size(); // captcha
            return c > 0 ? "present" : "none";                  // flag
        } catch (Exception e) {
            return "unknown";                                   // unknown
        }
    }

    static void log(String line) {
        LOG.add(line);                                          // buffer
    }
}