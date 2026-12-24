package com.faizan.jobbot;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class LogTap {
    private static final ByteArrayOutputStream BUF = new ByteArrayOutputStream();
    private static boolean installed;

    static synchronized void install() {
        if (installed) return;
        installed = true;
        System.setOut(tee(System.out));
        System.setErr(tee(System.err));
    }

    private static PrintStream tee(PrintStream real) {
        OutputStream o = new OutputStream() {
            @Override
            public void write(int b) { write(new byte[] {(byte) b}, 0, 1); }

            @Override
            public void write(byte[] b, int off, int len) {
                real.write(b, off, len);
                synchronized (BUF) { BUF.write(b, off, len); }
            }

            @Override
            public void flush() { real.flush(); }
        };
        return new PrintStream(o, true, StandardCharsets.UTF_8);
    }

    static void clear() { synchronized (BUF) { BUF.reset(); } }

    static String raw() {
        synchronized (BUF) { return BUF.toString(StandardCharsets.UTF_8); }
    }

    static boolean noise(String l) {
        return l.startsWith("WARNING:") || l.contains("org.openqa.selenium")
            || l.contains("Unable to find CDP") || l.trim().isEmpty();
    }

    static String mask(String l) {
        String m = l.replaceAll("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+", "[email]");
        return m.replaceAll("(?<!\\d)\\+?\\d[\\d ()-]{8,}\\d(?!\\d)", "[phone]");
    }

    static String clean() {
        StringBuilder b = new StringBuilder();
        for (String l : raw().split("\\R")) {
            if (!noise(l)) b.append(mask(l)).append('\n');
        }
        return b.toString();
    }
}