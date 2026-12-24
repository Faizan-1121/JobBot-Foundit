package com.faizan.jobbot.li;

import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class Notes {
    static final Path DIR = Path.of("D:\\System_Drive\\Desktop\\JobAI_NewQstn");

    static Path newRunFile(String portal) throws Exception {
        Files.createDirectories(DIR);
        String day = LocalDate.now().toString();
        int n;
        try (Connection c = Memory.open(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS runs(portal TEXT, day TEXT, n INT, PRIMARY KEY(portal, day))");
            String w = " WHERE portal='" + portal + "' AND day='" + day + "'";
            st.executeUpdate("INSERT OR IGNORE INTO runs VALUES('" + portal + "','" + day + "',0)");
            st.executeUpdate("UPDATE runs SET n=n+1" + w);
            try (ResultSet rs = st.executeQuery("SELECT n FROM runs" + w)) {
                rs.next();
                n = rs.getInt(1);
            }
        }
        return DIR.resolve("NewQstn_" + portal + "_" + day + "_" + n + ".txt");
    }

    static void add(Path file, String job, String link, List<String> questions) throws Exception {
        StringBuilder sb = new StringBuilder("JOB: " + job + "\nLINK: " + link + "\n");
        for (String q : questions) { String[] p = q.split(" ::: ", 2); sb.append("Q: ").append(p[0]).append("\n"); if (p.length > 1) sb.append("OPTIONS: ").append(p[1]).append("\n"); sb.append("A:\n"); }
        sb.append("\n");
        Files.writeString(file, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static void flush(StringBuilder rest, String job, String link, List<String> un) {
        if (un.isEmpty()) return;
        rest.append(job).append("\n").append(link).append("\n");
        for (String q : un) rest.append("Q: ").append(q).append("\nA:\n");
        rest.append("\n");
    }

    static int importAll() throws Exception {
        if (!Files.exists(DIR)) return 0;
        int saved = 0;
        List<Path> files;
        try (var s = Files.list(DIR)) {
            files = s.filter(p -> p.getFileName().toString().startsWith("NewQstn_linkedin_")).toList();
        }
        for (Path f : files) {
            StringBuilder rest = new StringBuilder();
            String job = "", link = "", q = null;
            List<String> un = new ArrayList<>();
            Map<String, String> ans = new LinkedHashMap<>();
            for (String line : Files.readAllLines(f)) {
                if (line.startsWith("JOB:")) {
                    if (q != null) { un.add(q); q = null; }
                    flush(rest, job, link, un);
                    job = line; link = ""; un = new ArrayList<>();
                } else if (line.startsWith("LINK:")) {
                    link = line;
                } else if (line.startsWith("Q:")) {
                    if (q != null) un.add(q);
                    q = line.substring(2).trim();
                } else if (line.startsWith("A:") && q != null) {
                    String a = line.substring(2).trim();
                    if (a.isEmpty()) un.add(q); else ans.put(q, a);
                    q = null;
                }
            }
            if (q != null) un.add(q);
            flush(rest, job, link, un);
            for (var e : ans.entrySet()) Memory.save(e.getKey(), e.getValue(), "user", 1);
            saved += ans.size();
            if (rest.length() == 0) Files.delete(f); else Files.writeString(f, rest.toString());
        }
        return saved;
    }
}