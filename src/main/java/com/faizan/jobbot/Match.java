package com.faizan.jobbot;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class Match {
    static final List<String> KEYWORDS = List.of("selenium", "selenium automation",
        "jira", "agile methodology", "opkey", "testng");
    static final Pattern JAVA = Pattern.compile("(?i)\\bjava(?![a-z])");
    static final Pattern TESTNG = Pattern.compile("(?i)\\btest\\s?ng(?![a-z])");

    static boolean hasJava(String t) { return JAVA.matcher(t).find(); }

    static boolean hasTestng(String t) { return TESTNG.matcher(t).find(); }

    static List<String> keywords(String t) {
        List<String> m = new ArrayList<>();
        String l = t.toLowerCase();
        for (String k : KEYWORDS) if (l.contains(k)) m.add(k);
        return m;
    }

    static String blocked(String title) {
        String l = title.toLowerCase();
        for (String b : Keywords.excluded()) {
            if (l.contains(b.toLowerCase())) return b.toLowerCase();
        }
        return null;
    }

    static String verdict(String title, String text) {
        String b = blocked(title);
        return b == null ? "PASS" : "SKIP title_" + b;
    }
}