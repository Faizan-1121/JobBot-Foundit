package com.faizan.jobbot;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateChecker {
    static final String CURRENT = "v1.2.2";                         // local version
    static final String API = "https://api.github.com/repos/Faizan-1121/JobBot-Foundit/releases/latest"; // repo
    static final String RELEASE_URL = "https://github.com/Faizan-1121/JobBot-Foundit/releases/latest"; // download page

    static class Info {
        final boolean available;
        final String current;
        final String latest;
        final String downloadUrl;
        final String error;

        Info(boolean available, String current, String latest, String downloadUrl, String error) {
            this.available = available;
            this.current = current;
            this.latest = latest;
            this.downloadUrl = downloadUrl;
            this.error = error;
        }
    }

    static Info check() {
        try {
            HttpClient c = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API))
                .header("Accept", "application/vnd.github+json")
                .GET()
                .build();
            HttpResponse<String> res = c.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                return new Info(false, CURRENT, "N/A", RELEASE_URL, "HTTP " + res.statusCode());
            }
            String body = res.body();
            Matcher tm = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").matcher(body);
            if (!tm.find()) {
                return new Info(false, CURRENT, "N/A", RELEASE_URL, "No tag_name");
            }
            String latest = tm.group(1);
            String dl = RELEASE_URL;
            Matcher dm = Pattern.compile("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.exe)\"").matcher(body);
            if (dm.find()) dl = dm.group(1);
            boolean newer = !latest.equals(CURRENT);
            return new Info(newer, CURRENT, newer ? latest : "N/A", dl, null);
        } catch (Exception e) {
            return new Info(false, CURRENT, "N/A", RELEASE_URL, e.getMessage());
        }
    }

    static File downloadToTemp(String url, java.util.function.IntConsumer onPercent) throws Exception { // stream download
        HttpClient c = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("User-Agent", "JobBotFoundit")
            .GET()
            .build();
        HttpResponse<InputStream> res = c.send(req, HttpResponse.BodyHandlers.ofInputStream());
        if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode());
        long total = res.headers().firstValueAsLong("Content-Length").orElse(-1L);
        File out = new File(System.getProperty("java.io.tmpdir"), "JobBot-Foundit-Update.exe"); // temp exe
        try (InputStream in = res.body(); OutputStream os = Files.newOutputStream(out.toPath())) {
            byte[] buf = new byte[8192];
            long read = 0;
            int n;
            int lastPct = -1;
            while ((n = in.read(buf)) > 0) {
                os.write(buf, 0, n);
                read += n;
                if (total > 0 && onPercent != null) {
                    int pct = (int) Math.min(100, read * 100 / total);
                    if (pct != lastPct) {
                        lastPct = pct;
                        onPercent.accept(pct);
                    }
                }
            }
        }
        return out;
    }

    static void launchInstaller(File exe) throws Exception {         // run downloaded installer
        new ProcessBuilder(exe.getAbsolutePath()).inheritIO().start(); // start exe
    }

    static String checkText() {
        Info i = check();
        if (i.error != null) return "Update check failed: " + i.error;
        if (!i.available) return "You are on the latest version (" + CURRENT + ").";
        return "New version available: " + i.latest + " (current: " + i.current + ").";
    }
}