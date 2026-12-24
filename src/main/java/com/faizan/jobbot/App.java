package com.faizan.jobbot;

import java.util.Scanner;

public class App {
    static final int MAX = 15;
    static final boolean LIVE = false;
    static final int PAGES = 10;
    static final String URL = "https://www.foundit.in/srp/results?query="
        + "%22Selenium%22%2C%22Selenium+Automation%22%2C%22Jira%22%2C%22Agile+Methodology%22"
        + "%2C%22opkey%22%2C%22Testng%22&experienceRanges=2%7E2&experience=2";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Runner.batch(() -> {
            Beep.done();
            System.out.println("Press ENTER to close");
            in.nextLine();
        });
    }
}