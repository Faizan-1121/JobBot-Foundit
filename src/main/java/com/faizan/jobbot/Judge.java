package com.faizan.jobbot;

import org.openqa.selenium.WebDriver;
import java.util.ArrayList;
import java.util.List;

public class Judge {
    static final List<String> mine = new ArrayList<>();

    static String why(String st) {
        if (st.startsWith("skipped_title_")) {
            return "title contains '" + st.substring(14).replace('_', ' ') + "'";
        }
        if (st.startsWith("skipped_")) return st.substring(8).replace('_', ' ');
        if (st.equals("external_apply")) return "Apply Now button, opens another site";
        if (st.equals("apply_blocked")) return Live.why;
        if (st.equals("apply_unconfirmed")) {
            return "no 'applied successfully' text after the click, check the Applied list";
        }
        if (st.equals("no_button")) return "no Apply button found for this job";
        return "";
    }

    static String status(String btns) {
        if (btns.contains("Applied")) return "already_applied";
        if (btns.contains("Quick Apply")) return "would_apply";
        if (btns.contains("Apply Now")) return "external_apply";
        return "no_button";
    }

    static String apply(WebDriver d, String title) throws Exception {
        boolean before = Cover.dialogOpen(d);
        String st = Live.apply(d, title);
        if (st.equals("apply_blocked")) return st;
        mine.add(title);
        if (!Cover.closeDialog(d) && !before) {
            System.out.println("DIALOG STUCK after an apply, stopping the batch");
            Control.requestStop();
        }
        return st;
    }
}