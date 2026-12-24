package com.faizan.jobbot.li;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.*;

public class DateFix {
    static final String[] FORMATS = {"dd/MM/yyyy", "MM/dd/yyyy", "yyyy-MM-dd", "dd-MM-yyyy", "dd MMM yyyy"};

    static boolean bad(JavascriptExecutor js, WebElement f) {
        return Boolean.TRUE.equals(js.executeScript(NoticeFix.BAD, f));
    }

    static void run(WebDriver d, JavascriptExecutor js) throws Exception {
        Thread.sleep(800);
        LocalDate day = LocalDate.now().plusDays(7);
        for (WebElement f : d.findElements(By.cssSelector("dialog input[type=text]"))) {
            try {
                String label = ((String) js.executeScript(Filler.LABEL, f)).toLowerCase();
                if (!label.contains("date") || label.contains("birth")) continue;
                if (!bad(js, f)) continue;
                for (String fmt : FORMATS) {
                    Typer.set(d, js, f, day.format(DateTimeFormatter.ofPattern(fmt)));
                    Thread.sleep(700);
                    if (!bad(js, f)) {
                        System.out.println("DATE SET format=" + fmt);
                        break;
                    }
                }
            } catch (StaleElementReferenceException e) {
                System.out.println("DATE CHECK stale");
            }
        }
    }
}