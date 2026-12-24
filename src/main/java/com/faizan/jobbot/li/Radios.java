package com.faizan.jobbot.li;

import java.util.*;
import org.openqa.selenium.*;

public class Radios {
    static boolean any(String s, String... w) {
        for (String x : w) if (s.contains(x)) return true;
        return false;
    }

    static String rule(String q) {
        String s = q.toLowerCase();
        if (any(s, "guidewire", "gosu", "gtui", "billingcenter", "powercurve")) return "No";
        if (any(s, "serving/served", "served notice")) return "Yes";
        if (any(s, "serving notice", "on a notice period") && !any(s, "immediate")) return "No";
        if (any(s, "sponsorship", "post-employment", "suite of products", "partner or customer", "non-compete", "financial interest", "family relationship", "personal or family")) return "No";
        if (any(s, "immediate joiner", "available to join", "join immediate", "relocat", "background check", "face to face", "face-to-face")) return "Yes";
        if (any(s, "residing in", "located in", "live in", "based in", "currently in")) return any(s, "bangalore", "bengaluru", "india") ? "Yes" : "No";
        if (any(s, "banking", "bfsi")) return "Yes";
        if (any(s, "3 years", "4 years", "5 years", "6 years", "7 years", "8 years", "5-8", "5?8", "min. of 3", "minimum of 3")) return "No";
        if (s.matches(".*\\bjava\\b.*") && !any(s, "python", "aws", "azure", "docker", "kubernetes", "at least two", "rest assured", "gatling", "karate")) return "Yes";
        if (any(s, "selenium") && !any(s, "python", "aws", "azure", "docker", "kubernetes", "at least two")) return "Yes";
        if (any(s, "experience", "proficien", "knowledge", "exposure", "hands-on", "ability", "strong", "worked", "familiar")) {
            if (any(s, "python", "shell", "nosql", "aws", "azure", "cloud", "docker", "kubernetes", "karate", "gatling", "rest assured", "github actions", "gitlab", "jenkins", "playwright", "cypress", "jmeter", "etl", "appium", "uipath", "llm", "copilot", "chatgpt", "agentic", "typescript", "javascript", "performance", "load testing", "mobile", "ci/cd", "pipeline", "telecom")) return "No";
            if (any(s, "java", "testng", "maven", "pom", "opkey", "manual", "functional", "regression", "integration", "api", "jira", "agile", "scrum", "defect", "test case", "automation", "sql", "git", "postman", "system testing", "framework")) return "Yes";
        }
        if (any(s, "comfortable", "willing", "ready to", "ready for", "open to", "ok for", "okay with", "available for", "able to", "available to")) return "Yes";
        if (any(s, "experience", "knowledge", "exposure", "worked", "familiar", "proficien")) return "No";
        return null;
    }

    static List<String> names(WebDriver d) {
        List<String> out = new ArrayList<String>();
        for (WebElement r : d.findElements(By.cssSelector("dialog input[type=radio]"))) {
            String n = r.getAttribute("name");
            if (n != null && !out.contains(n)) out.add(n);
        }
        return out;
    }

    static List<WebElement> group(WebDriver d, String name) {
        List<WebElement> a = new ArrayList<WebElement>();
        for (WebElement r : d.findElements(By.cssSelector("dialog input[type=radio]"))) {
            if (name.equals(r.getAttribute("name"))) a.add(r);
        }
        return a;
    }

    static final String OPT = "var r=arguments[0];var l=r.closest('label');if(!l&&r.id){l=document.querySelector('label[for=\"'+r.id+'\"]');}var t=l?l.innerText:'';var p=r.parentElement;for(var i=0;i<3&&(!t||!t.trim())&&p;i++){t=p.innerText;p=p.parentElement;}return (t||'').trim();";

    static String optText(JavascriptExecutor js, WebElement r) {
        Object o = js.executeScript(OPT, r);
        return o == null ? "" : o.toString().trim();
    }

    static boolean pickBy(JavascriptExecutor js, List<WebElement> a, String[] want, String not) {
        for (String w : want) {
            for (WebElement r : a) {
                String t = optText(js, r).toLowerCase();
                if (t.contains(w) && (not == null || !t.contains(not))) {
                    js.executeScript("arguments[0].click();", r);
                    System.out.println("RADIO CHOICE: " + t + " selected=" + r.isSelected());
                    return true;
                }
            }
        }
        return false;
    }

    static boolean yesNo(JavascriptExecutor js, List<WebElement> a) {
        if (a.size() != 2) return false;
        String t0 = optText(js, a.get(0)).toLowerCase();
        String t1 = optText(js, a.get(1)).toLowerCase();
        if (t0.isEmpty() && t1.isEmpty()) return true;
        return t0.startsWith("yes") || t1.startsWith("yes") || t0.startsWith("no") || t1.startsWith("no");
    }

    static boolean pickYears(JavascriptExecutor js, List<WebElement> a) {
        for (WebElement r : a) {
            String t = optText(js, r).toLowerCase();
            boolean hit = false;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("([0-9]+) *(-|to) *([0-9]+)").matcher(t);
            if (m.find() && 2 >= Integer.parseInt(m.group(1)) && 2 <= Integer.parseInt(m.group(3))) hit = true;
            java.util.regex.Matcher l = java.util.regex.Pattern.compile("(less than|under|below) *([0-9]+)").matcher(t);
            if (l.find() && 2 < Integer.parseInt(l.group(2))) hit = true;
            if (hit) {
                js.executeScript("arguments[0].click();", r);
                System.out.println("RADIO CHOICE: " + t + " selected=" + r.isSelected());
                return true;
            }
        }
        return false;
    }
    static void one(WebDriver d, JavascriptExecutor js, String name, List<String> unknown) throws Exception {
        List<WebElement> a = group(d, name);
        boolean done = false;
        for (WebElement r : a) if (r.isSelected()) done = true;
        if (done) return;
        if (a.size() < 2) return;
        String q = (String) js.executeScript(Filler.LABEL, a.get(0));
        if (!yesNo(js, a)) {
            String ql = q.toLowerCase();
            boolean ok = false;
            if (ql.contains("notice") || ql.contains("join")) ok = pickBy(js, a, new String[]{"immediate", "0-15", "15 day", "0-30", "1 month", "30 day"}, null);
            else if (ql.contains("year")) ok = pickYears(js, a);
            else if (ql.contains("gender")) ok = pickBy(js, a, new String[]{"male"}, "female");
            else if (ql.contains("location")) ok = pickBy(js, a, new String[]{"bangalore", "bengaluru"}, null);
            if (!ok) {
                List<String> o = new ArrayList<String>();
                for (WebElement r : a) o.add(optText(js, r));
                System.out.println("UNKNOWN RADIO: " + q);
                unknown.add(q + " ::: " + String.join(" / ", o));
            }
            return;
        }
        String ans = rule(q);
        if (ans == null) {
            String m = Memory.lookup(q);
            if (m != null) {
                if (m.equalsIgnoreCase("yes")) ans = m;
                if (m.equalsIgnoreCase("no")) ans = m;
            }
        }
        if (ans == null) {
            System.out.println("UNKNOWN RADIO: " + q);
            unknown.add(q + " ::: Yes / No");
            return;
        }
        WebElement t = a.get(ans.equalsIgnoreCase("yes") ? 0 : 1);
        js.executeScript("arguments[0].click();", t);
        System.out.println("RADIO: " + q + " = " + ans + " selected=" + group(d, name).get(ans.equalsIgnoreCase("yes") ? 0 : 1).isSelected());
    }

    static List<String> fill(WebDriver d, JavascriptExecutor js) throws Exception {
        List<String> unknown = new ArrayList<String>();
        for (String name : names(d)) {
            try {
                one(d, js, name, unknown);
            } catch (StaleElementReferenceException e) {
                Thread.sleep(1000);
                one(d, js, name, unknown);
            }
        }
        return unknown;
    }
}