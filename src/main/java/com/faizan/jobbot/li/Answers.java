package com.faizan.jobbot.li;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Answers {
    static JsonObject P;

    static void load() throws Exception {
        if (P == null) P = JsonParser.parseString(Files.readString(Path.of("profile.json"))).getAsJsonObject();
    }

    static String s(String key) {
        return P.get(key).getAsString();
    }

    static boolean has(String q, String... words) {
        for (String w : words) if (q.contains(w)) return true;
        return false;
    }

    static String pick(List<String> opts, String... wanted) {
        for (String w : wanted)
            for (String o : opts) if (o.equalsIgnoreCase(w)) return o;
        for (String w : wanted)
            for (String o : opts) if (o.toLowerCase().contains(w)) return o;
        return null;
    }

    static String whole(String q, String v) { if (q.contains("whole number") || q.contains("integer")) { return String.valueOf((int) Math.floor(Double.parseDouble(v))); } return v; }

    static String answer(String raw, String type, List<String> opts, int maxLen) throws Exception {
        load();
        String q = " " + Memory.norm(raw) + " ";
        if (has(q, "linkedin") && has(q, "url", "profile") && P.has("linkedinUrl")) return s("linkedinUrl");
        if (has(q, "phone") && !has(q, "country code", "extension")) return s("phone");
        if (has(q, "address line 2", "website")) return null;
        if (q.trim().equals("linkedin") && P.has("linkedinUrl")) return s("linkedinUrl");
        if (has(q, "address line", "street")) return "Bangalore";
        if (has(q, "address line", "street")) return "Bangalore";
        if (has(q, "start date", "joining date", "available from")) return java.time.LocalDate.now().plusDays(7).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        if (has(q, "expect", "excepted", "desired") && has(q, "ctc", "salary", "compensation") && !has(q, "monthly", "lakh", "lpa")) return s("expectedCtc");
        if (q.trim().startsWith("currency")) return opts.isEmpty() ? "INR" : pick(opts, "inr", "indian");
        if (has(q, "variable") && has(q, "salary", "ctc", "pay")) return "0";
        if (has(q, "current") && has(q, "ctc", "salary") && has(q, "lpa", "lakh")) return "8.75";
        if (has(q, "work authorization", "work authorisation")) return opts.isEmpty() ? "Authorized to work in India" : pick(opts, "authorized", "citizen");
        if (has(q, "nationality", "citizenship")) return opts.isEmpty() ? "Indian" : pick(opts, "indian", "india");
        if (has(q, "full name")) return s("fullName");
        if (has(q, "yyyymmdd", "ddmmyy", "lwd")) {
            String[] w = s("lastWorkingDate").split("/");
            if (has(q, "yyyymmdd")) return has(q, "served") ? w[2] + w[1] + w[0] : "0";
            return w[0] + w[1] + w[2].substring(2);
        }
        if (has(q, "last working")) return s("lastWorkingDate");
        if (has(q, "on a notice period", "serving notice") && !has(q, "last working")) return "No";
        if (has(q, "photo")) return null;
        if (has(q, "lakh", "lpa") && has(q, "expected", "desired", "ectc") && !has(q, "monthly")) return "10";
        if (has(q, "lakh", "monthly", "benefits")) return null;
        if (has(q, "days") && opts.isEmpty()) return s("noticePeriodDays");
        if (has(q, "start a new role", "before you can start")) { if (!opts.isEmpty()) return pick(opts, "immediate", "15"); return type.equals("number") ? s("noticePeriodDays") : s("noticePeriodText"); }
        if (has(q, "notice period", "when can you join", "how soon can you join")) {
            if (!opts.isEmpty()) return pick(opts, "immediate", "15");
            return type.equals("number") ? s("noticePeriodDays") : s("noticePeriodText");
        }
        if (has(q, "expected") && has(q, "ctc", "compensation", "salary")) return s("expectedCtc");
        if (has(q, "current") && has(q, "ctc", "compensation", "salary")) return s("currentCtc");
        if (has(q, "ectc")) return s("expectedCtc");
        if (has(q, "ctc") && !has(q, "desired", "expected")) return s("currentCtc");
        if (has(q, "total yoe", "yoe")) return s("automationYears");
        if (has(q, "total it exp", "it experience")) return s("automationYears");
        if (has(q, "offer") && has(q, "in hand")) return opts.isEmpty() ? s("offerInHand") : pick(opts, "no");
        if (has(q, "relocat")) return opts.isEmpty() ? s("relocation") : pick(opts, "yes");
        if (has(q, "managed team", "manage team", "managed a team")) return s("managedTeam");
        if (has(q, "additional months")) return opts.isEmpty() ? "0" : pick(opts, "0");
        if (has(q, "english") && !opts.isEmpty()) return pick(opts, "advanced");
        if (has(q, "banking", "bfsi")) { if (has(q, "year", "how many", "how much")) return opts.isEmpty() ? "2" : pick(opts, "2"); return opts.isEmpty() ? "Yes" : pick(opts, "yes"); }
        if (has(q, "playwright", "cypress", "python", " aws ", "azure", "docker", "kubernetes", "karate", "gatling", "jmeter", "appium", "telecom") && has(q, "year", "experience") && !has(q, "selenium")) return opts.isEmpty() ? "0" : pick(opts, "0");
        if (has(q, "years") && has(q, "experience")) {
            if (has(q, "manual")) return s("manualYears");
            if (has(q, "opkey")) return s("opkeyYears");
            if (has(q, "selenium", "automation", " java ")) return s("automationYears");
            return whole(q, s("automationYears"));
        }
        if (has(q, "highest") && has(q, "degree", "qualification")) return s("degree");
        if (has(q, "currently based", "current location", "where are you located")) return s("city");
        if (has(q, "certification")) return s("certifications");
        if (has(q, "tools", "technologies", "proficient")) return s("tools");
        if (has(q, "reason") && has(q, "new opportunity", "leaving", "change")) return maxLen >= 300 ? s("reasonFull") : s("reasonShort");
        if (has(q, "communication") && has(q, "rate", "scale")) return s("communicationRating");
        return null;
    }
}
