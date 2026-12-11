package com.suanss.workpair;

import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
import java.util.List;

/** Exposes only generated reports and temporary camera outputs via per-URI grants. */
public final class ShareProvider extends ContentProvider {
    @Override public boolean onCreate() { return true; }
    public static Uri uri(Context context, File file) {
        return new Uri.Builder().scheme("content").authority(context.getPackageName() + ".files")
                .appendPath(file.getParentFile().getName()).appendPath(file.getName()).build();
    }
    private File resolve(Uri uri) throws FileNotFoundException {
        List<String> parts = uri.getPathSegments();
        if (parts.size() != 2 || (!parts.get(0).equals("reports") && !parts.get(0).equals("capture"))) throw new FileNotFoundException("Unsupported export path");
        String name = parts.get(1);
        if (!name.matches("[a-f0-9-]{36}\\.(pdf|jpg)")) throw new FileNotFoundException("Invalid filename");
        File base = new File(getContext().getCacheDir(), parts.get(0));
        File file = new File(base, name);
        try { if (!file.getCanonicalFile().getParentFile().equals(base.getCanonicalFile())) throw new FileNotFoundException("Invalid export path"); }
        catch (IOException error) { throw new FileNotFoundException("Invalid export path"); }
        return file;
    }
    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = resolve(uri);
        if (!mode.equals("r") && !(uri.getPathSegments().get(0).equals("capture") && (mode.equals("w") || mode.equals("rw") || mode.equals("rwt")))) throw new FileNotFoundException("Read-only report");
        int flags = mode.equals("r") ? ParcelFileDescriptor.MODE_READ_ONLY : ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
        return ParcelFileDescriptor.open(file, flags);
    }
    @Override public String getType(Uri uri) { return uri.getLastPathSegment() != null && uri.getLastPathSegment().endsWith(".pdf") ? "application/pdf" : "image/jpeg"; }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File file = resolve(uri);
            String[] columns = projection == null ? new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE} : projection;
            MatrixCursor cursor = new MatrixCursor(columns, 1);
            MatrixCursor.RowBuilder row = cursor.newRow();
            for (String column : columns) {
                if (column.equals(OpenableColumns.DISPLAY_NAME)) row.add("WorkPair-report." + (getType(uri).equals("application/pdf") ? "pdf" : "jpg"));
                else if (column.equals(OpenableColumns.SIZE)) row.add(file.length());
                else row.add(null);
            }
            return cursor;
        } catch (FileNotFoundException error) { return null; }
    }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { throw new UnsupportedOperationException(); }
}
