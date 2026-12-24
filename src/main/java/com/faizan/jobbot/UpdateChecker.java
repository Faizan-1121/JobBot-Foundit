package com.faizan.jobbot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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

    static String checkText() {
        Info i = check();
        if (i.error != null) return "Update check failed: " + i.error;
        if (!i.available) return "You are on the latest version (" + CURRENT + ").";
        return "New version available: " + i.latest + " (current: " + i.current + ").";
    }
}