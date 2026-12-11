package com.suanss.workpair;

import android.content.Context;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;

/** Local-only, atomic metadata and owned photo copies. Never silently replaces corrupt data. */
public final class ReportStore {
    public final File root;
    public final File photos;
    public final ArrayList<Project> projects = new ArrayList<>();
    public String company = "";
    public String loadError = "";
    private final AtomicFile metadata;
    private static final long MAX_ARCHIVE_BYTES = 200L * 1024 * 1024;
    private static final int MAX_METADATA_BYTES = 8 * 1024 * 1024;
    private static final int MAX_PHOTO_BYTES = 20 * 1024 * 1024;

    public ReportStore(Context context) { this(new File(context.getFilesDir(), "workpair")); }
    public ReportStore(File directory) {
        root = directory;
        photos = new File(root, "photos");
        metadata = new AtomicFile(new File(root, "reports.json"));
        if (!photos.isDirectory() && !photos.mkdirs()) { loadError = "Local storage is unavailable."; return; }
        try (FileInputStream stream = metadata.openRead()) {
            apply(parse(new String(readBounded(stream, MAX_METADATA_BYTES), StandardCharsets.UTF_8)));
        } catch (FileNotFoundException ignored) {
            // A new installation has no metadata yet.
        } catch (Exception error) {
            loadError = "Saved reports could not be read. Existing files were kept. Restore a backup before editing.";
        }
    }
    public Project find(String id) {
        for (Project project : projects) if (project.id.equals(id)) return project;
        return null;
    }
    public File photo(String name) throws IOException {
        if (!ReportRules.validMedia(name)) throw new IOException("Invalid photo filename");
        return new File(photos, name);
    }
    public void save() throws IOException {
        if (!loadError.isEmpty()) throw new IOException(loadError);
        try { writeMetadata(snapshot().toString()); }
        catch (JSONException error) { throw new IOException("Report data could not be encoded", error); }
    }
    private void writeMetadata(String text) throws IOException {
        FileOutputStream stream = null;
        try {
            stream = metadata.startWrite();
            stream.write(text.getBytes(StandardCharsets.UTF_8));
            metadata.finishWrite(stream);
        } catch (IOException error) {
            if (stream != null) metadata.failWrite(stream);
            throw error;
        }
    }
    private JSONObject snapshot() throws JSONException {
        JSONArray reports = new JSONArray();
        for (Project project : projects) reports.put(project.json());
        return new JSONObject().put("schema", 1).put("company", company).put("projects", reports);
    }
    private static final class State {
        String company;
        final ArrayList<Project> projects = new ArrayList<>();
    }
    private State parse(String text) throws JSONException {
        JSONObject json = new JSONObject(text);
        if (json.getInt("schema") != 1) throw new JSONException("Unsupported backup version");
        State state = new State();
        state.company = Project.bounded(json, "company", 120);
        JSONArray reports = json.getJSONArray("projects");
        if (reports.length() > ReportRules.MAX_PROJECTS) throw new JSONException("Too many reports");
        HashSet<String> ids = new HashSet<>();
        for (int i = 0; i < reports.length(); i++) {
            Project project = Project.parse(reports.getJSONObject(i));
            if (!ids.add(project.id)) throw new JSONException("Duplicate report identifier");
            state.projects.add(project);
        }
        return state;
    }
    private void apply(State state) {
        company = state.company;
        projects.clear();
        projects.addAll(state.projects);
    }
    private static Set<String> mediaFor(Collection<Project> projects) {
        Set<String> names = new HashSet<>();
        for (Project project : projects) for (Project.Pair pair : project.pairs) {
            if (!pair.before.isEmpty()) names.add(pair.before);
            if (!pair.after.isEmpty()) names.add(pair.after);
        }
        return names;
    }
    public void backup(OutputStream output) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            byte[] json = snapshot().toString().getBytes(StandardCharsets.UTF_8);
            zip.putNextEntry(new ZipEntry("reports.json"));
            zip.write(json);
            zip.closeEntry();
            for (String name : mediaFor(projects)) {
                File file = photo(name);
                if (!file.isFile()) throw new IOException("A report photo is missing. The backup was not completed.");
                zip.putNextEntry(new ZipEntry("photos/" + name));
                Files.copy(file.toPath(), zip);
                zip.closeEntry();
            }
        } catch (JSONException error) { throw new IOException("Could not encode backup", error); }
    }
    public void restore(InputStream input) throws IOException {
        // Decode and validate the entire archive before touching current metadata or photos.
        Map<String, File> media = new HashMap<>();
        File staging = new File(root, "restore-" + ReportRules.id());
        if (!staging.mkdirs()) throw new IOException("Restore storage is unavailable");
        String jsonText = null;
        long size = 0;
        HashSet<String> entries = new HashSet<>();
        try {
        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory() || !entries.add(name)) throw new IOException("Invalid backup entry");
                boolean isJson = name.equals("reports.json");
                if (!isJson && !(name.startsWith("photos/") && ReportRules.validMedia(name.substring(7)))) throw new IOException("Unexpected backup path");
                if (entries.size() > 1 + ReportRules.MAX_PROJECTS * ReportRules.MAX_PAIRS * 2) throw new IOException("Backup contains too many files");
                if (isJson) {
                    byte[] data = readBounded(zip, MAX_METADATA_BYTES);
                    size += data.length;
                    jsonText = new String(data, StandardCharsets.UTF_8);
                } else {
                    File file = new File(staging, name.substring(7));
                    long total = 0;
                    try (FileOutputStream output = new FileOutputStream(file)) {
                        byte[] buffer = new byte[8192];
                        int read;
                        while ((read = zip.read(buffer)) != -1) {
                            total += read;
                            if (total > MAX_PHOTO_BYTES || size + total > MAX_ARCHIVE_BYTES) throw new IOException("Backup is too large");
                            output.write(buffer, 0, read);
                        }
                    }
                    size += total;
                    media.put(name.substring(7), file);
                }
                if (size > MAX_ARCHIVE_BYTES) throw new IOException("Backup is too large");
                zip.closeEntry();
            }
        }
        if (jsonText == null) throw new IOException("This is not a WorkPair backup");
        final State state;
        try { state = parse(jsonText); }
        catch (JSONException error) { throw new IOException("Backup report data is invalid", error); }
        Set<String> referenced = mediaFor(state.projects);
        if (!media.keySet().equals(referenced)) throw new IOException("Backup photos are missing or unexpected");
        // Remap all media to fresh IDs. A failed restore cannot overwrite current photos.
        Map<String, String> remap = new HashMap<>();
        ArrayList<File> created = new ArrayList<>();
        boolean committed = false;
        try {
            for (String name : referenced) {
                File staged = media.get(name);
                android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                android.graphics.BitmapFactory.decodeFile(staged.getPath(), options);
                if (options.outWidth < 1 || options.outHeight < 1 || options.outWidth > 20000 || options.outHeight > 20000) throw new IOException("Backup contains an invalid image");
                String newName = ReportRules.id() + ".jpg";
                File file = photo(newName);
                created.add(file);
                Files.move(staged.toPath(), file.toPath());
                remap.put(name, newName);
            }
            for (Project project : state.projects) for (Project.Pair pair : project.pairs) {
                if (!pair.before.isEmpty()) pair.before = remap.get(pair.before);
                if (!pair.after.isEmpty()) pair.after = remap.get(pair.after);
            }
            JSONArray reports = new JSONArray();
            for (Project project : state.projects) reports.put(project.json());
            JSONObject result = new JSONObject().put("schema", 1).put("company", state.company).put("projects", reports);
            writeMetadata(result.toString());
            committed = true;
            apply(state);
            loadError = "";
        } catch (JSONException error) { throw new IOException("Backup could not be restored", error); }
        finally { if (!committed) for (File file : created) { if (file.exists()) file.delete(); } }
        } finally {
            File[] stagedFiles = staging.listFiles();
            if (stagedFiles != null) for (File file : stagedFiles) file.delete();
            staging.delete();
        }
    }
    static byte[] readBounded(InputStream stream, int max) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        int total = 0;
        while ((read = stream.read(buffer)) != -1) {
            total += read;
            if (total > max) throw new IOException("File exceeds the supported size");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }
}
