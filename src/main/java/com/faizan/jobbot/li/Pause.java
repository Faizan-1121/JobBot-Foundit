package com.faizan.jobbot.li;

public class Pause {
    static boolean hold() throws Exception {
        System.out.println("STOP: last page reached, Submit was NOT clicked (submit is not built yet)");
        return false;
    }
}