package com.faizan.jobbot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDate;

public class Gemini {
    static final String[] MODELS = {"gemini-3.8-flash", "gemini-3.5-flash-lite"}; // primary + fallback
    static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(30)).build();        // client
    static int calls;                                           // daily calls
    static String day = LocalDate.now().toString();             // day

    static String key() {
        try {
            File f = new File(AppDir.settings(), "gemini.key"); // key file
            if (!f.exists()) return "";                         // missing
            return Files.readString(f.toPath(), StandardCharsets.UTF_8).trim(); // read
        } catch (Exception e) {
            return "";                                          // error
        }
    }

    static String ask(String prompt, String snapshot) {         // call gemini with fallback
        String k = key();                                       // key
        if (k.isEmpty()) { System.out.println("GEMINI KEY MISSING"); return null; } // missing
        String today = LocalDate.now().toString();              // today
        if (!today.equals(day)) { day = today; calls = 0; }     // reset
        calls++;                                                // count
        JsonObject part = new JsonObject();                     // part
        part.addProperty("text", prompt + "\n\nPAGE_SNAPSHOT_JSON:\n" + snapshot); // text
        JsonArray parts = new JsonArray();                      // parts
        parts.add(part);                                        // add
        JsonObject content = new JsonObject();                  // content
        content.add("parts", parts);                            // parts
        JsonArray contents = new JsonArray();                   // contents
        contents.add(content);                                  // add
        JsonObject gen = new JsonObject();                      // config
        gen.addProperty("temperature", 0.1);                    // low temp
        gen.addProperty("responseMimeType", "application/json");// json
        JsonObject root = new JsonObject();                     // root
        root.add("contents", contents);                         // contents
        root.add("generationConfig", gen);                      // config
        String body = root.toString();                          // body
        for (String model : MODELS) {                           // try models
            String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent";                   // endpoint
            for (int attempt = 0; attempt < 2; attempt++) {     // retry
                try {
                    HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(url + "?key=" + k))     // uri
                        .timeout(Duration.ofSeconds(90))        // timeout
                        .header("Content-Type", "application/json") // json
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)) // body
                        .build();                               // build
                    HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString()); // send
                    int code = res.statusCode();                // status
                    if (code == 200) return extract(res.body()); // ok
                    if (code == 429 || code == 503) {           // busy
                        long wait = 2500L * (attempt + 1);      // backoff
                        System.out.println("GEMINI " + model + " " + code + " retry " + wait + "ms"); // log
                        Thread.sleep(wait);                     // wait
                        continue;                               // retry
                    }
                    System.out.println("GEMINI " + model + " ERR " + code + " " + res.body()); // log
                    break;                                      // next model
                } catch (Exception e) {
                    System.out.println("GEMINI " + model + " EX " + e.getClass().getSimpleName()); // log
                    try { Thread.sleep(1500L * (attempt + 1)); } catch (Exception ignored) { } // wait
                }
            }
        }
        return null;                                            // give up
    }

    static String extract(String body) {                        // extract candidate text
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject(); // parse
            JsonArray candidates = root.getAsJsonArray("candidates"); // candidates
            if (candidates == null || candidates.size() == 0) return null; // none
            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content"); // content
            if (content == null) return null;                   // none
            JsonArray parts = content.getAsJsonArray("parts");  // parts
            if (parts == null || parts.size() == 0) return null;// none
            JsonObject part = parts.get(0).getAsJsonObject();   // first part
            return part.has("text") ? part.get("text").getAsString().trim() : null; // text
        } catch (Exception e) {
            System.out.println("GEMINI PARSE ERR " + e.getClass().getSimpleName()); // log
            return null;                                        // fail
        }
    }

    static String prompt() {                                    // agent prompt
        return "You are a browser automation agent completing a job application form. "
            + "Return ONLY valid JSON: {\"actions\":[{\"type\":\"click|type|select|upload|wait|submit|blocked\","
            + "\"selector\":\"css selector present in snapshot\",\"value\":\"text value or option\",\"reason\":\"short reason\"}]}. "
            + "Rules: use only selectors present in PAGE_SNAPSHOT_JSON; never invent fields or options; "
            + "fill known local fields (name/email/phone) only if present; never submit automatically — "
            + "when the form is complete and the final submit button is visible, return exactly one action {\"type\":\"submit\",\"selector\":\"submit button css\",\"reason\":\"form complete\"}. "
            + "If login, CAPTCHA, OTP, account creation, payment, or unknown required field blocks progress, "
            + "return exactly {\"actions\":[{\"type\":\"blocked\",\"reason\":\"specific reason\"}]}. "
            + "Do not include any text outside JSON.";
    }
}