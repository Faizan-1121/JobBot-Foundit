package com.faizan.jobbot;

import javax.swing.SwingUtilities;

public class UiEvents implements Events.Listener {
    final MainWindow w;                                         // window reference

    UiEvents(MainWindow w) { this.w = w; }                      // constructor

    @Override
    public void batchStart(int total, int max, boolean live) {
        SwingUtilities.invokeLater(() -> {
            w.jobs.begin(total, max);                           // begin jobs card
            w.bar.driver("Active", Theme.GREEN);                // driver active
        });
    }

    @Override
    public void item(int n, int total, String title) {
        SwingUtilities.invokeLater(() -> w.jobs.working(n, total, title)); // update item
    }

    @Override
    public void step(int done, int of, String label) {
        SwingUtilities.invokeLater(() -> w.jobs.step(done, of, label)); // update step
    }

    @Override
    public void outcome(String title, String status, String reason) {
        SwingUtilities.invokeLater(() -> {
            Result r = new Result(title, status, reason, "", // result with time
                java.time.LocalTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")), "");
            Store.add(title, status, reason, "");           // store result
            w.jobs.result(Store.of("All").get(Store.of("All").size() - 1)); // add row
            w.summary.refresh();                            // refresh counts
        });
    }

    @Override
    public void batchEnd(String summary, boolean stopped) {
        SwingUtilities.invokeLater(() -> w.jobs.finish(summary, stopped)); // finish
    }
}