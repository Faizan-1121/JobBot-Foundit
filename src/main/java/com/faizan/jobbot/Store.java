package com.faizan.jobbot;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Store {
    static final File DIR = AppDir.shots();                     // screenshot folder
    private static final List<Result> ALL = Collections.synchronizedList(new ArrayList<>()); // results

    static void reset() {
        ALL.clear();                                            // clear results
        File[] old = DIR.listFiles((dir, name) -> name.endsWith(".png")); // old screenshots
        if (old != null) for (File f : old) f.delete();         // remove old shots
    }

    static void add(String title, String status, String reason, String shot) {
        ALL.add(new Result(title, status, reason, shot));       // legacy add
    }

    static void add(String title, String status, String reason, String shot, String company) {
        String timing = java.time.LocalTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")); // current time
        ALL.add(new Result(title, status, reason, shot, timing, company)); // add with timing
    }

    static int count(String category) {                         // count per category
        int n = 0;
        synchronized (ALL) {
            for (Result r : ALL) if (category.equals("All") || r.category.equals(category)) n++;
        }
        return n;
    }

    static List<Result> of(String category) {
        List<Result> out = new ArrayList<>();
        synchronized (ALL) {
            for (Result r : ALL) {
                if (category.equals("All") || r.category.equals(category)) out.add(r);
            }
        }
        return out;
    }
}