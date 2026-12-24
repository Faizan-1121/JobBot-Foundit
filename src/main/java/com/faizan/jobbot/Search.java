package com.faizan.jobbot;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Search {
    static String url() {
        List<String> l = Keywords.included();
        if (l.isEmpty()) return null;
        StringBuilder q = new StringBuilder();
        for (String k : l) {
            if (q.length() > 0) q.append(',');
            q.append('"').append(k).append('"');
        }
        String e = URLEncoder.encode(q.toString(), StandardCharsets.UTF_8);
        return "https://www.foundit.in/srp/results?query=" + e
            + "&experienceRanges=2%7E2&experience=2";
    }
}