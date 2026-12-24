package com.faizan.jobbot.li;

import java.sql.*;
import java.util.*;

public class Memory {
    static final String DB = "jdbc:sqlite:data/qa.db";

    static String norm(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }

    static Connection open() throws Exception {
        Connection c = DriverManager.getConnection(DB);
        try (Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS qa(q TEXT PRIMARY KEY, a TEXT, source TEXT, reviewed INT DEFAULT 0)");
        }
        return c;
    }

    static double sim(String a, String b) {
        Set<String> x = new HashSet<>(Arrays.asList(a.split(" ")));
        Set<String> y = new HashSet<>(Arrays.asList(b.split(" ")));
        Set<String> inter = new HashSet<>(x);
        inter.retainAll(y);
        Set<String> uni = new HashSet<>(x);
        uni.addAll(y);
        return uni.isEmpty() ? 0 : (double) inter.size() / uni.size();
    }

    static String lookup(String raw) throws Exception {
        String q = norm(raw);
        try (Connection c = open(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT q,a FROM qa")) {
            String best = null; double bs = 0;
            while (rs.next()) {
                String k = rs.getString(1);
                if (k.equals(q)) return rs.getString(2);
                double s = sim(q, k);
                if (s > bs) { bs = s; best = rs.getString(2); }
            }
            return bs >= 0.8 ? best : null;
        }
    }

    static void save(String raw, String answer, String source, int reviewed) throws Exception {
        try (Connection c = open(); PreparedStatement p = c.prepareStatement("INSERT OR REPLACE INTO qa VALUES(?,?,?,?)")) {
            p.setString(1, norm(raw)); p.setString(2, answer); p.setString(3, source); p.setInt(4, reviewed);
            p.executeUpdate();
        }
    }
}