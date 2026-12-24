package com.faizan.jobbot;

import javax.swing.SwingUtilities;

public class UiMain {
    public static void main(String[] args) {
        LogTap.install();                                       // capture logs
        Theme.apply(true);                                      // apply dark theme
        SwingUtilities.invokeLater(() -> new MainWindow().show()); // open window
    }
}