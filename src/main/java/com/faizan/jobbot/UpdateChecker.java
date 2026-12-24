package com.faizan.jobbot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateChecker {
    static final String CURRENT = "v1.2.0";                         // local version
    static final String API = "https://api.github.com/repos/Faizan-1121/JobBot-Foundit/releases/latest"; // repo

    static String check() {
        try {
            HttpClient c = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))               // timeout
                .build();
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API))                               // uri
                .header("Accept", "application/vnd.github+json")    // header
                .GET()                                              // method
                .build();
            HttpResponse<String> res = c.send(req, HttpResponse.BodyHandlers.ofString()); // send
            if (res.statusCode() != 200) return "Update check failed: HTTP " + res.statusCode(); // error
            Matcher m = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").matcher(res.body()); // parse
            if (!m.find()) return "Update check failed: no tag_name"; // parse error
            String latest = m.group(1);                             // latest tag
            if (latest.equals(CURRENT)) return "You are on the latest version (" + CURRENT + ")."; // same
            return "New version available: " + latest + " (current: " + CURRENT + ")."; // newer
        } catch (Exception e) {
            return "Update check failed: " + e.getMessage();       // network error
        }
    }
}