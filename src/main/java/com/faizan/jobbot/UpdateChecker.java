package com.faizan.jobbot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateChecker {
    static final String CURRENT = "v1.2.1";                         // local version
    static final String API = "https://api.github.com/repos/Faizan-1121/JobBot-Foundit/releases/latest"; // repo
    static final String RELEASE_URL = "https://github.com/Faizan-1121/JobBot-Foundit/releases/latest"; // download page

    static class Info {
        final boolean available;                                    // update available
        final String current;                                       // current version
        final String latest;                                        // latest version or N/A
        final String downloadUrl;                                   // asset or release page
        final String error;                                         // error message

        Info(boolean available, String current, String latest, String downloadUrl, String error) {
            this.available = available;                             // store
            this.current = current;                                 // store
            this.latest = latest;                                   // store
            this.downloadUrl = downloadUrl;                         // store
            this.error = error;                                     // store
        }
    }

    static Info check() {                                           // full check result
        try {
            HttpClient c = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))              // timeout
                .build();
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API))                               // uri
                .header("Accept", "application/vnd.github+json")    // header
                .GET()                                              // method
                .build();
            HttpResponse<String> res = c.send(req, HttpResponse.BodyHandlers.ofString()); // send
            if (res.statusCode() != 200) {
                return new Info(false, CURRENT, "N/A", RELEASE_URL, "HTTP " + res.statusCode()); // error
            }
            String body = res.body();                               // json
            Matcher tm = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").matcher(body); // tag
            if (!tm.find()) {
                return new Info(false, CURRENT, "N/A", RELEASE_URL, "No tag_name"); // error
            }
            String latest = tm.group(1);                            // latest tag
            String dl = RELEASE_URL;                                // default page
            Matcher dm = Pattern.compile("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.exe)\"").matcher(body); // exe asset
            if (dm.find()) dl = dm.group(1);                        // direct exe url
            boolean newer = !latest.equals(CURRENT);                // newer tag
            return new Info(newer, CURRENT, newer ? latest : "N/A", dl, null); // result
        } catch (Exception e) {
            return new Info(false, CURRENT, "N/A", RELEASE_URL, e.getMessage()); // network error
        }
    }

    static String checkText() {                                     // simple text (kept for compat)
        Info i = check();                                           // run
        if (i.error != null) return "Update check failed: " + i.error; // error
        if (!i.available) return "You are on the latest version (" + CURRENT + ")."; // up to date
        return "New version available: " + i.latest + " (current: " + i.current + ")."; // newer
    }
}