package com.faizan.jobbot;

public class Result {
    final String title, status, category, reason, shot;         // result fields
    final String timing, company;                               // display columns

    Result(String title, String status, String reason, String shot) {
        this(title, status, reason, shot, "", "");              // legacy constructor
    }

    Result(String title, String status, String reason, String shot, String timing, String company) {
        this.title = title;                                     // job title
        this.status = status;                                   // raw status code
        this.category = Outcome.category(status);               // mapped category
        this.reason = reason == null ? "" : reason;             // human reason
        this.shot = shot == null ? "" : shot;                   // screenshot path
        this.timing = timing == null ? "" : timing;             // HH:mm:ss
        this.company = company == null ? "" : company;          // company / platform
    }

    @Override
    public String toString() {
        return title + "   |   " + (reason.isEmpty() ? category : reason);
    }
}