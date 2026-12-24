package com.faizan.jobbot;

import java.io.File;

public class AppDir {
    static File root() { return new File(System.getProperty("user.dir")); } // app root (works anywhere)
    static File data() { return dir("data"); }                  // data dir
    static File phase0() { return dir("data/phase0"); }         // phase0 captures
    static File settings() { return dir("settings"); }          // settings dir
    static File shots() { return dir("shots"); }                // screenshots
    static File chrome() { return dir("chrome-profile"); }      // portable chrome profile
    static File qaDb() { return new File(data(), "qa.db"); }    // qa.db path
    static File resumeDir() { return new File(root(), "Job_BOT"); } // resume folder

    static File dir(String rel) {
        File f = new File(root(), rel);                         // resolve
        f.mkdirs();                                             // ensure exists
        return f;                                               // return
    }
}