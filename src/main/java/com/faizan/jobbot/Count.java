package com.faizan.jobbot;
import java.sql.*;
public class Count {
    public static void main(String[] a) throws Exception {
        try (Connection c = Memory.open(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT status, COUNT(*) FROM jobs GROUP BY status")) {
            while (r.next()) System.out.println(r.getString(1) + " = " + r.getInt(2));
        }
    }
}
