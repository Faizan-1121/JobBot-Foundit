package com.faizan.jobbot.li;

import java.util.ArrayList;

public class ExpFix {
    static boolean redo(String label, String cur) {
        try {
            String q = label.toLowerCase();
            if (!(q.contains("year") && q.contains("experience"))) return false;
            String a = Answers.answer(label, "text", new ArrayList<String>(), 20);
            if (a == null) return false;
            String c = cur.trim().toLowerCase();
            boolean same = c.equals(a.toLowerCase()) || c.startsWith(a.toLowerCase() + " ");
            if (!same) System.out.println("EXP OVERWRITE: " + cur + " -> " + a);
            return !same;
        } catch (Exception e) {
            return false;
        }
    }
}