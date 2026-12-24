package com.faizan.jobbot;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class Hide {
    static final String PS = """
        Add-Type -TypeDefinition @'
        using System;
        using System.Collections.Generic;
        using System.Runtime.InteropServices;
        public class W {
          public delegate bool P(IntPtr h, IntPtr l);
          [DllImport("user32.dll")] static extern bool EnumWindows(P f, IntPtr l);
          [DllImport("user32.dll")] static extern uint GetWindowThreadProcessId(IntPtr h, out uint p);
          [DllImport("user32.dll")] static extern bool IsWindowVisible(IntPtr h);
          [DllImport("user32.dll")] static extern bool ShowWindow(IntPtr h, int c);
          public static int Hide(HashSet<uint> ids) {
            int n = 0;
            EnumWindows((h, l) => {
              uint p; GetWindowThreadProcessId(h, out p);
              if (ids.Contains(p) && IsWindowVisible(h)) { ShowWindow(h, 0); n++; }
              return true; }, IntPtr.Zero);
            return n; }
        }
        '@
        $ids = New-Object 'System.Collections.Generic.HashSet[uint32]'
        Get-CimInstance Win32_Process -Filter "Name='chrome.exe'" |
          Where-Object { $_.CommandLine -like '*FounditBot*chrome-profile*' } |
          ForEach-Object { [void]$ids.Add([uint32]$_.ProcessId) }
        [W]::Hide($ids)
        """;

    static void run() {
        try {
            File f = File.createTempFile("hide", ".ps1");
            Files.writeString(f.toPath(), PS, StandardCharsets.UTF_8);
            Process p = new ProcessBuilder("powershell", "-NoProfile", "-ExecutionPolicy",
                "Bypass", "-File", f.getAbsolutePath()).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .trim().replace("\n", " ");
            p.waitFor();
            f.delete();
            if (out.length() > 200) out = out.substring(0, 200);
            System.out.println("HIDE windows hidden: " + out);
        } catch (Exception e) {
            System.out.println("HIDE failed: " + e.getClass().getSimpleName());
        }
    }
}