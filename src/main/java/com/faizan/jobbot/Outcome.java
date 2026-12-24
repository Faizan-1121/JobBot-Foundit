package com.faizan.jobbot;

import java.awt.Color;

public class Outcome {
    static final Color BLUE = new Color(90, 160, 255);
    static final Color GREEN = new Color(70, 190, 90);
    static final Color ORANGE = new Color(230, 150, 40);
    static final Color RED = new Color(240, 80, 80);
    static final String[] ORDER = {"Success", "Already done", "Needs input",
        "Failed", "Skipped", "External", "Dry run"};

    static String category(String st) {
        if (st.equals("applied")) return "Success";
        if (st.equals("already_applied")) return "Already done";
        if (st.equals("external_apply")) return "External";
        if (st.equals("would_apply")) return "Dry run";
        if (st.equals("needs_input")) return "Needs input";
        if (st.startsWith("skipped_")) return "Skipped";
        return "Failed";
    }

    static Color color(String cat) {
        switch (cat) {
            case "Success": return GREEN;
            case "Failed": return RED;
            case "Needs input": return ORANGE;
            case "Dry run": return BLUE;
            default: return Color.GRAY;
        }
    }

    static String text(String cat, String st, String why) {
        String r = why;
        if (cat.equals("Failed") && r.isEmpty()) r = st.replace('_', ' ');
        return r.isEmpty() ? cat : cat + ": " + r;
    }
}