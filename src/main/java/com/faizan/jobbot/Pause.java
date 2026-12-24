package com.faizan.jobbot;

public class Pause {
    static boolean hold() throws Exception {
        System.out.println("STOP: last page reached, Submit was NOT clicked (submit is not built yet)");
        return false;
    }
}