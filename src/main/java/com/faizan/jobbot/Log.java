package com.faizan.jobbot;

import java.sql.*;

public class Log {
    static void init() throws Exception {
        try (Connection c = Memory.open(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS jobs(id TEXT PRIMARY KEY, title TEXT, status TEXT, reason TEXT, at TEXT)");
        }
    }

    static boolean done(String id) throws Exception {
        init();
        try (Connection c = Memory.open(); PreparedStatement p = c.prepareStatement("SELECT status FROM jobs WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (!rs.next()) return false;
                String s = rs.getString(1);
                return s.equals("applied") || s.equals("jd_fail") || s.equals("submit_unconfirmed") || s.equals("already_applied") || s.equals("skipped");
            }
        }
    }

    static void put(String id, String title, String status, String reason) throws Exception {
        init();
        try (Connection c = Memory.open(); PreparedStatement p = c.prepareStatement("INSERT OR REPLACE INTO jobs VALUES(?,?,?,?,datetime('now','localtime'))")) {
            p.setString(1, id); p.setString(2, title); p.setString(3, status); p.setString(4, reason);
            p.executeUpdate();
        }
    }
}