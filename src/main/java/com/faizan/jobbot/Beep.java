package com.faizan.jobbot;

public class Beep {
    static void done() {
        try {
            String cmd = "Add-Type -AssemblyName System.Speech; (New-Object System.Speech.Synthesis.SpeechSynthesizer).Speak('Batch run is completed')";
            new ProcessBuilder("powershell", "-NoProfile", "-Command", cmd).start().waitFor();
        } catch (Exception e) {
            java.awt.Toolkit.getDefaultToolkit().beep();
        }
    }
}