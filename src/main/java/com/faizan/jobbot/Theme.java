package com.faizan.jobbot;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import javax.swing.*;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class Theme {
    static final Color BG        = new Color(10, 16, 28);       // window background
    static final Color TOP       = new Color(14, 22, 38);       // top bar
    static final Color CARD      = new Color(17, 26, 44);       // card surface
    static final Color CARD_HEAD = new Color(24, 36, 58);       // header surface
    static final Color BORDER    = new Color(38, 52, 80);       // subtle border
    static final Color TEXT      = new Color(228, 235, 246);    // primary text
    static final Color MUTED     = new Color(148, 163, 184);    // secondary text
    static final Color GREEN     = new Color(34, 170, 98);      // start button
    static final Color AMBER     = new Color(200, 145, 30);     // pause button
    static final Color RED       = new Color(220, 62, 62);      // stop button / live
    static final Color BLUE      = new Color(47, 109, 246);     // accent

    static void apply(boolean dark) {
        Map<String, String> d = new HashMap<>();                // defaults map
        d.put("@background", "#0a101c");                        // dark bg
        d.put("@accentColor", "#2f6df6");                       // accent
        d.put("@popupMenu.borderWidth", "0");                   // no square border
        d.put("@popupMenu.arc", "20");                          // round popup
        d.put("@menuBarItem.arc", "18");                        // round top menu
        d.put("@menuItem.arc", "14");                           // round item
        d.put("@button.arc", "18");                             // round button
        d.put("@component.arc", "18");                          // round input
        FlatLaf.setGlobalExtraDefaults(d);                      // apply defaults
        FlatDarkLaf.setup();                                    // dark base
        UIManager.put("Button.arc", 18);                        // round buttons
        UIManager.put("Component.arc", 18);                     // round inputs
        UIManager.put("PopupMenu.background", CARD);            // match app card surface
        UIManager.put("PopupMenu.foreground", TEXT);            // popup text
        UIManager.put("PopupMenu.borderColor", BORDER);         // popup border
        UIManager.put("PopupMenu.arc", 20);                     // round popup
        UIManager.put("PopupMenu.borderWidth", 0);              // remove square border
        UIManager.put("MenuItem.background", CARD);             // match card surface
        UIManager.put("MenuItem.foreground", TEXT);             // item text
        UIManager.put("MenuItem.selectionBackground", CARD_HEAD); // hover fill
        UIManager.put("MenuItem.arc", 14);                      // round item
        UIManager.put("MenuBarItem.background", new Color(0, 0, 0, 0)); // transparent bg
        UIManager.put("MenuBarItem.selectionBackground", new Color(24, 36, 58, 220)); // soft hover
        UIManager.put("MenuBarItem.selectionArc", 20);          // round selection
        FlatLaf.updateUI();                                     // refresh UI
    }
}