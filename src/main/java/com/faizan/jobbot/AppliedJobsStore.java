package com.faizan.jobbot;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class AppliedJobsStore {
    static final Set<String> CACHE = new HashSet<>();           // loaded IDs for today

    static File file() {                                        // daily file
        String d = LocalDate.now().toString();                  // yyyy-MM-dd
        return new File(AppDir.data(), "applied_" + d + ".txt"); // data/applied_YYYY-MM-DD.txt
    }

    static synchronized void load() {                           // load today's IDs
        CACHE.clear();                                          // reset cache
        File f = file();                                        // daily file
        if (!f.exists()) return;                                // nothing yet
        try {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) { // read lines
                String id = line.trim();                        // trim
                if (!id.isEmpty()) CACHE.add(id);               // store ID
            }
        } catch (Exception e) {
            System.out.println("APPLIED STORE READ ERROR " + e.getClass().getSimpleName()); // log
        }
    }

    static synchronized boolean contains(String jobId) {        // check already recorded
        if (jobId == null || jobId.isEmpty()) return false;     // guard
        return CACHE.contains(jobId);                           // cached check
    }

    static synchronized void add(String jobId, String status) { // record confirmed applied
        if (Settings.live == false) return;                     // never write in DRY RUN
        if (jobId == null || jobId.isEmpty()) return;           // guard
        if (!CACHE.add(jobId)) return;                          // already recorded
        try {
            File f = file();                                    // daily file
            f.getParentFile().mkdirs();                         // ensure folder
            String line = jobId + " | " + status + " | " + System.currentTimeMillis() + System.lineSeparator(); // row
            Files.write(f.toPath(), line.getBytes(StandardCharsets.UTF_8),
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND);       // append row
        } catch (Exception e) {
            System.out.println("APPLIED STORE WRITE ERROR " + e.getClass().getSimpleName()); // log
        }
    }
}