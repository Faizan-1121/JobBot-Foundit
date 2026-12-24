package com.faizan.jobbot;

import java.util.*;

public class Summary {
    static Map<String, Integer> c = new LinkedHashMap<String, Integer>();

    static void add(String status) {
        c.put(status, c.containsKey(status) ? c.get(status) + 1 : 1);
    }

    static int n(String k) {
        return c.containsKey(k) ? c.get(k) : 0;
    }

    static void show() {
        int applied = n("applied") + n("submit_unconfirmed");
        int failed = n("error") + n("jd_unread");
        String m = "Applied: " + applied
            + "\nDry run reached Submit: " + n("dry_run")
            + "\nNeeds your answers (notes file): " + n("unknown_q")
            + "\nAlready applied: " + n("already_applied")
            + "\nSkipped (JD mismatch): " + n("jd_fail")
            + "\nFailed (error): " + failed
            + "\n\nAll: " + c;
        final String msg = m;
        Thread t = new Thread(new Runnable() {
            public void run() {
                javax.swing.JOptionPane.showMessageDialog(null, msg, "JobBot run finished", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        });
        t.setDaemon(true);
        t.start();
    }
}