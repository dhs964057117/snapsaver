package com.suanss.workpair;

import java.util.Locale;
import java.util.UUID;

/** Pure rules shared by the UI, storage boundary and export naming. */
public final class ReportRules {
    private ReportRules() { }
    public static final int MAX_PROJECTS = 300;
    public static final int MAX_PAIRS = 40;
    public static final int MAX_NOTES = 4000;
    public static String id() { return UUID.randomUUID().toString(); }
    public static boolean validId(String id) {
        return id != null && id.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}");
    }
    public static boolean validMedia(String name) {
        return name != null && name.endsWith(".jpg") && validId(name.substring(0, name.length() - 4));
    }
    public static String clean(String input, int max) {
        if (input == null) return "";
        String value = input.replace("\r\n", "\n").replace('\r', '\n').replace("\u0000", "");
        int count = value.codePointCount(0, value.length());
        return count <= max ? value : value.substring(0, value.offsetByCodePoints(0, max));
    }
    public static String exportName(String title) {
        String safe = clean(title, 64).trim().replaceAll("[^\\p{L}\\p{N}._ -]", "_");
        safe = safe.replaceAll("^[. ]+|[. ]+$", "");
        return (safe.isEmpty() ? "work-report" : safe) + ".pdf";
    }
    public static String readableCount(int count) {
        return String.format(Locale.US, "%d %s", count, count == 1 ? "work item" : "work items");
    }
}
