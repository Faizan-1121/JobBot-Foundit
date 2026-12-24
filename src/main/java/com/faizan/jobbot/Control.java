package com.faizan.jobbot;

public class Control {
    private static volatile boolean stop;
    private static volatile boolean pause;

    static void reset() {
        stop = false;
        pause = false;
    }

    static void requestStop() {
        stop = true;
        pause = false;
    }

    static boolean stopped() { return stop; }

    static void pause(boolean p) { pause = p; }

    static boolean paused() { return pause; }

    static void waitIfPaused() {
        while (pause && !stop) hold(200);
    }

    static void sleep(long ms) {
        long end = System.currentTimeMillis() + ms;
        while (!stop && System.currentTimeMillis() < end) {
            long left = end - System.currentTimeMillis();
            try {
                Thread.sleep(Math.max(1, Math.min(200, left)));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    static void hold(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}