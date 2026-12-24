package com.faizan.jobbot.li;

import java.util.List;

public class Smart {
    static boolean any(String s, String... w) {
        for (String x : w) if (s.contains(x)) return true;
        return false;
    }

    static String top(List<String> opts) {
        String[] k = {"expert", "advanced", "excellent", "very strong", "strong", "high"};
        for (String w : k) for (String o : opts) if (o.toLowerCase().contains(w)) return o;
        String best = null;
        double max = -1;
        boolean allNum = true;
        for (String o : opts) {
            String t = o.trim();
            if (t.isEmpty() || t.toLowerCase().startsWith("select")) continue;
            try {
                double v = Double.parseDouble(t);
                if (v > max) { max = v; best = o; }
            } catch (NumberFormatException e) {
                allNum = false;
            }
        }
        if (allNum && best != null) return best;
        String last = null;
        for (String o : opts) if (!o.trim().isEmpty() && !o.toLowerCase().startsWith("select")) last = o;
        return last;
    }

    static String guess(String label, String type, List<String> opts) {
        String q = label.toLowerCase().trim();
        if (any(q, "salary", "ctc", "compensation", "lakh", "lpa", "monthly", "benefit", "notice", "photo", "password")) return null;
        if (q.equals("headline") || q.equals("headline*")) return "SDET - Selenium, Java, TestNG, Opkey";
        if (q.contains("english") && !opts.isEmpty()) {
            for (String o : opts) {
                String l = o.toLowerCase();
                if (any(l, "advanced", "fluent", "professional", "c1")) return o;
            }
            return null;
        }
        if (any(q, "how strong", "rate your", "rate yourself", "skill level", "level of expertise", "expertise")) {
            if (!opts.isEmpty()) return top(opts);
            if (any(q, "out of 10", "1-10", "1 to 10", "/10")) return "10";
            return "5";
        }
        if (q.contains("oop") && any(q, "explain", "describe")) {
            return "Encapsulation, inheritance, polymorphism and abstraction. I use them in Selenium frameworks built with Java, Page Object Model and base classes.";
        }
        if (any(q, "what did you do", "previous experience", "responsibilit", "relevant for the position") && !any(q, "year", "how many")) {
            return "Manual and automation testing with Selenium, Java, TestNG and Maven. Test case design, regression and API testing, defect tracking in JIRA, Agile/Scrum.";
        }        boolean yn = false;
        for (String o : opts) if (o.equalsIgnoreCase("yes") || o.equalsIgnoreCase("no")) yn = true;
        if (yn) return Radios.rule(label);
        if (any(q, "explain", "describe")) return null;
        if (any(q, "year", "experience", " exp")) {
            if (any(q, "python", "shell", "nosql", "aws", "azure", "cloud", "docker", "kubernetes", "karate", "gatling", "rest assured", "github actions", "gitlab", "jenkins", "playwright", "cypress", "bfsi", "telecom", "powercurve", "jmeter", "etl", "appium", "uipath", "llm", "typescript", "javascript", "performance", "mobile", "ci/cd", "continuous", "master data", "mdm", "oracle")) return "0";
            if (any(q, "selenium", "java", "testng", "maven", "opkey", "manual", "qa", "quality", "test", "automation", "software", "it ", "total", "overall", "relevant", "engineer", "work experience", "api", "sql", "jira", "agile")) return "2";
            return "0";
        }
        return null;
    }
}