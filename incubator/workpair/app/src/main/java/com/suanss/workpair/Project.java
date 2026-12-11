package com.suanss.workpair;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;

public final class Project {
    public String id = ReportRules.id();
    public String title = "";
    public String client = "";
    public String date = LocalDate.now().toString();
    public long updated = System.currentTimeMillis();
    public boolean demo;
    public final ArrayList<Pair> pairs = new ArrayList<>();

    public static final class Pair {
        public String id = ReportRules.id();
        public String title = "";
        public String notes = "";
        public String before = "";
        public String after = "";
        JSONObject json() throws JSONException {
            return new JSONObject().put("id", id).put("title", title).put("notes", notes).put("before", before).put("after", after);
        }
        static Pair parse(JSONObject json) throws JSONException {
            Pair pair = new Pair();
            pair.id = json.getString("id");
            if (!ReportRules.validId(pair.id)) throw new JSONException("Invalid item identifier");
            pair.title = bounded(json, "title", 120);
            pair.notes = bounded(json, "notes", ReportRules.MAX_NOTES);
            pair.before = media(json.optString("before"));
            pair.after = media(json.optString("after"));
            return pair;
        }
    }

    public Pair find(String pairId) {
        for (Pair pair : pairs) if (pair.id.equals(pairId)) return pair;
        return null;
    }
    public int photoCount() {
        int count = 0;
        for (Pair pair : pairs) { if (!pair.before.isEmpty()) count++; if (!pair.after.isEmpty()) count++; }
        return count;
    }
    public JSONObject json() throws JSONException {
        JSONArray items = new JSONArray();
        for (Pair pair : pairs) items.put(pair.json());
        return new JSONObject().put("id", id).put("title", title).put("client", client).put("date", date)
                .put("updated", updated).put("demo", demo).put("pairs", items);
    }
    public Project copy() throws JSONException { return parse(json()); }
    public static Project parse(JSONObject json) throws JSONException {
        Project project = new Project();
        project.id = json.getString("id");
        if (!ReportRules.validId(project.id)) throw new JSONException("Invalid report identifier");
        project.title = bounded(json, "title", 120);
        project.client = bounded(json, "client", 160);
        project.date = bounded(json, "date", 40);
        project.updated = json.optLong("updated", 0);
        project.demo = json.optBoolean("demo");
        JSONArray items = json.getJSONArray("pairs");
        if (items.length() > ReportRules.MAX_PAIRS) throw new JSONException("Too many items in one report");
        HashSet<String> ids = new HashSet<>();
        for (int i = 0; i < items.length(); i++) {
            Pair pair = Pair.parse(items.getJSONObject(i));
            if (!ids.add(pair.id)) throw new JSONException("Duplicate item identifier");
            project.pairs.add(pair);
        }
        return project;
    }
    static String bounded(JSONObject json, String key, int max) throws JSONException {
        String text = json.optString(key, "");
        if (text.codePointCount(0, text.length()) > max || text.indexOf('\0') >= 0) throw new JSONException("Invalid " + key);
        return text;
    }
    static String media(String value) throws JSONException {
        if (!value.isEmpty() && !ReportRules.validMedia(value)) throw new JSONException("Invalid photo reference");
        return value;
    }
}
