package com.faizan.jobbot;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class Shot {
    static int seq;

    static String take(WebDriver d, String title) {
        try {
            Store.DIR.mkdirs();
            String safe = title.replaceAll("[^A-Za-z0-9]+", "_");
            if (safe.length() > 40) safe = safe.substring(0, 40);
            File f = new File(Store.DIR, (++seq) + "_" + safe + ".png");
            File src = ((TakesScreenshot) d).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return f.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }
}