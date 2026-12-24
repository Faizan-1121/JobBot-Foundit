package com.faizan.jobbot;

public class Settings {
    static volatile int cap = App.MAX;                          // max applies
    static volatile boolean headless;                           // headless browser
    static volatile boolean live;                               // live apply mode
    static volatile String browser = "Chrome";                  // selected browser
    static volatile boolean aiFill = true;                      // AI fill external sites
}