package com.faizan.jobbot;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Keywords {
    static final File FILE = new File(AppDir.settings(), "keywords.txt");
    static final List<String> inc = new CopyOnWriteArrayList<>();
    static final List<String> exc = new CopyOnWriteArrayList<>();

    static {
        if (!load()) defaults();
    }

    static String clean(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }

    static int find(List<String> l, String k) {
        for (int i = 0; i < l.size(); i++) if (l.get(i).equalsIgnoreCase(k)) return i;
        return -1;
    }

    static void defaults() {
        for (String k : new String[] {"Selenium", "Selenium Automation", "Jira",
            "Agile Methodology", "opkey", "Testng"}) inc.add(k);
        for (String k : new String[] {"manager", "support", "administrator", "admin",
            "telecom", "data analyst", "owner", "firmware devops"}) exc.add(k);
        save();
    }

    static boolean load() {
        try {
            if (!FILE.exists()) return false;
            for (String l : Files.readAllLines(FILE.toPath(), StandardCharsets.UTF_8)) {
                String k = clean(l.length() > 2 ? l.substring(2) : "");
                if (k.isEmpty()) continue;
                if (l.startsWith("I:")) inc.add(k);
                if (l.startsWith("E:")) exc.add(k);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static synchronized void save() {
        try {
            FILE.getParentFile().mkdirs();
            List<String> out = new ArrayList<>();
            for (String k : inc) out.add("I:" + k);
            for (String k : exc) out.add("E:" + k);
            Files.write(FILE.toPath(), out, StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.out.println("Could not save keywords: " + e.getClass().getSimpleName());
        }
    }

    static synchronized String add(String raw, boolean include) {
        String k = clean(raw);
        if (k.isEmpty()) return "Type a keyword first.";
        List<String> to = include ? inc : exc;
        List<String> from = include ? exc : inc;
        String side = include ? "Include" : "Exclude";
        int x = find(from, k);
        if (x >= 0) from.remove(x);
        if (find(to, k) < 0) to.add(k);
        else if (x < 0) return "Already in " + side + ": " + k;
        save();
        return (x >= 0 ? "Moved to " : "Added to ") + side + ": " + k;
    }

    static synchronized void remove(String k, boolean include) {
        List<String> l = include ? inc : exc;
        int i = find(l, k);
        if (i >= 0) {
            l.remove(i);
            save();
        }
    }

    static List<String> included() { return new ArrayList<>(inc); }

    static List<String> excluded() { return new ArrayList<>(exc); }
}