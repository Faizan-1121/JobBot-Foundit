package com.faizan.jobbot;

public class Events {
    interface Listener {
        void batchStart(int total, int max, boolean live);
        void item(int n, int total, String title);
        void step(int done, int of, String label);
        void outcome(String title, String status, String reason);
        void batchEnd(String summary, boolean stopped);
    }

    static volatile Listener L;                                 // active listener

    static void batchStart(int total, int max, boolean live) {  // fire batch start
        Listener l = L; if (l == null) return;
        try { l.batchStart(total, max, live); } catch (RuntimeException e) { }
    }

    static void item(int n, int total, String title) {          // fire item start
        Listener l = L; if (l == null) return;
        try { l.item(n, total, title); } catch (RuntimeException e) { }
    }

    static void step(int done, int of, String label) {          // fire step change
        Listener l = L; if (l == null) return;
        try { l.step(done, of, label); } catch (RuntimeException e) { }
    }

    static void outcome(String title, String status, String reason) { // fire item outcome
        Listener l = L; if (l == null) return;
        try { l.outcome(title, status, reason); } catch (RuntimeException e) { }
    }

    static void batchEnd(String summary, boolean stopped) {     // fire batch end
        Listener l = L; if (l == null) return;
        try { l.batchEnd(summary, stopped); } catch (RuntimeException e) { }
    }
}