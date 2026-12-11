package com.suanss.workpair;

import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import java.io.*;
import java.util.*;

/** A4 reports with real pagination. Export never stamps an invented capture time. */
public final class ReportExporter {
    private static final int WIDTH = 595;
    private static final int HEIGHT = 842;
    private static final int INK = Color.rgb(31, 53, 47);
    private static final int TEAL = Color.rgb(8, 127, 114);
    private static final int MUTED = Color.rgb(102, 116, 109);
    private ReportExporter() { }
    private static final class Page {
        Project.Pair item;
        boolean first;
        final ArrayList<String> lines = new ArrayList<>();
    }
    public static File pdf(File cache, ReportStore store, Project project, String company) throws IOException {
        if (project.pairs.isEmpty()) throw new IOException("Add a work item before exporting");
        for (Project.Pair pair : project.pairs) {
            if (!pair.before.isEmpty() && !store.photo(pair.before).isFile()) throw new IOException("A before photo is missing. Add it again before exporting.");
            if (!pair.after.isEmpty() && !store.photo(pair.after).isFile()) throw new IOException("An after photo is missing. Add it again before exporting.");
        }
        File directory = new File(cache, "reports");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Export storage is unavailable");
        File destination = new File(directory, ReportRules.id() + ".pdf");
        ArrayList<Page> pages = paginate(project, company);
        PdfDocument document = new PdfDocument();
        try {
            for (int i = 0; i < pages.size(); i++) {
                PdfDocument.Page page = document.startPage(new PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, i + 1).create());
                draw(page.getCanvas(), store, project, company, pages.get(i), i + 1, pages.size());
                document.finishPage(page);
            }
            try (FileOutputStream output = new FileOutputStream(destination)) { document.writeTo(output); }
        } catch (Exception error) {
            destination.delete();
            if (error instanceof IOException) throw (IOException) error;
            throw new IOException("The report could not be generated", error);
        } finally { document.close(); }
        return destination;
    }
    private static int itemEndY(Project project, String company, Project.Pair pair) {
        int y = 85 + wrap(project.title.trim().isEmpty() ? "Work report" : project.title, paint(22, INK, true), 507).size() * 27;
        String heading = (company.trim().isEmpty() ? "" : company + "  |  ") + "Report date: " + project.date;
        y += wrap(heading, paint(11, MUTED, false), 507).size() * 16;
        if (!project.client.trim().isEmpty()) y += wrap("Prepared for: " + project.client, paint(11, MUTED, false), 507).size() * 16;
        y = Math.max(y + 28, 185);
        return y + wrap(pair.title.trim().isEmpty() ? "Work item" : pair.title, paint(15, INK, true), 507).size() * 20;
    }
    private static int noteCapacity(Project project, String company, Project.Pair pair, boolean first) {
        int y = itemEndY(project, company, pair);
        y += first ? 62 + Math.min(225, Math.max(100, 680 - y - 30)) : 48;
        return Math.max(1, (765 - y) / 18 + 1);
    }
    private static ArrayList<Page> paginate(Project project, String company) {
        ArrayList<Page> pages = new ArrayList<>();
        Paint text = paint(12, INK, false);
        for (Project.Pair pair : project.pairs) {
            ArrayList<String> lines = wrap(pair.notes.trim().isEmpty() ? "No additional notes." : pair.notes, text, 507);
            Page page = new Page(); page.item = pair; page.first = true;
            int capacity = noteCapacity(project, company, pair, true);
            for (String line : lines) {
                if (page.lines.size() == capacity) {
                    pages.add(page);
                    page = new Page(); page.item = pair; page.first = false;
                    capacity = noteCapacity(project, company, pair, false);
                }
                page.lines.add(line);
            }
            pages.add(page);
        }
        return pages;
    }
    private static void draw(Canvas canvas, ReportStore store, Project project, String company, Page page, int index, int total) throws IOException {
        canvas.drawColor(Color.WHITE);
        Paint paint = paint(11, TEAL, true);
        canvas.drawText("WORK COMPLETION REPORT", 44, 48, paint);
        paint = paint(22, INK, true);
        int y = 85;
        for (String line : wrap(project.title.trim().isEmpty() ? "Work report" : project.title, paint, 507)) { canvas.drawText(line, 44, y, paint); y += 27; }
        paint = paint(11, MUTED, false);
        String heading = (company.trim().isEmpty() ? "" : company + "  |  ") + "Report date: " + project.date;
        for (String line : wrap(heading, paint, 507)) { canvas.drawText(line, 44, y + 2, paint); y += 16; }
        if (!project.client.trim().isEmpty()) for (String line : wrap("Prepared for: " + project.client, paint, 507)) { canvas.drawText(line, 44, y + 2, paint); y += 16; }
        y = Math.max(y + 28, 185);
        paint = paint(15, INK, true);
        for (String line : wrap(page.item.title.trim().isEmpty() ? "Work item" : page.item.title, paint, 507)) { canvas.drawText(line, 44, y, paint); y += 20; }
        if (page.first) {
            int imageHeight = Math.min(225, Math.max(100, 680 - y - 30));
            y += 20;
            canvas.drawText("BEFORE", 44, y, paint(10, MUTED, true));
            canvas.drawText("AFTER", 305, y, paint(10, TEAL, true));
            y += 10;
            image(canvas, store, page.item.before, new RectF(44, y, 290, y + imageHeight));
            image(canvas, store, page.item.after, new RectF(305, y, 551, y + imageHeight));
            y += imageHeight + 32;
        } else {
            y += 20;
            canvas.drawText("NOTES CONTINUED", 44, y, paint(10, MUTED, true));
            y += 28;
        }
        paint = paint(12, INK, false);
        for (String line : page.lines) { canvas.drawText(line, 44, y, paint); y += 18; }
        Paint line = paint(1, Color.rgb(219, 226, 220), false);
        canvas.drawLine(44, 783, 551, 783, line);
        canvas.drawText(project.demo ? "DEMO / Illustrations only, not client work" : "Prepared from the photos and notes provided.", 44, 804, paint(9, MUTED, false));
        canvas.drawText(index + " / " + total, 511, 804, paint(9, MUTED, false));
    }
    private static void image(Canvas canvas, ReportStore store, String filename, RectF area) throws IOException {
        canvas.drawRoundRect(area, 8, 8, paint(1, Color.rgb(242, 245, 240), false));
        if (filename.isEmpty()) {
            canvas.drawText("No photo provided", area.left + 70, area.centerY(), paint(11, MUTED, false));
            return;
        }
        Bitmap bitmap = Photos.decode(store.photo(filename), 1400);
        if (bitmap == null) throw new IOException("One of the report photos could not be decoded");
        float scale = Math.min(area.width() / bitmap.getWidth(), area.height() / bitmap.getHeight());
        float width = bitmap.getWidth() * scale;
        float height = bitmap.getHeight() * scale;
        RectF destination = new RectF(area.centerX() - width / 2, area.centerY() - height / 2, area.centerX() + width / 2, area.centerY() + height / 2);
        canvas.drawBitmap(bitmap, null, destination, paint(1, INK, false));
        bitmap.recycle();
    }
    private static Paint paint(float size, int color, boolean bold) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return paint;
    }
    static ArrayList<String> wrap(String text, Paint paint, float width) {
        ArrayList<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) { lines.add(""); continue; }
            int offset = 0;
            while (offset < paragraph.length()) {
                int count = paint.breakText(paragraph, offset, paragraph.length(), true, width, null);
                count = Math.max(1, count);
                if (offset + count < paragraph.length() && Character.isHighSurrogate(paragraph.charAt(offset + count - 1))) count--;
                count = Math.max(1, count);
                if (offset + count < paragraph.length()) {
                    int space = paragraph.lastIndexOf(' ', offset + count - 1);
                    if (space > offset + count / 2) count = space - offset + 1;
                }
                lines.add(paragraph.substring(offset, offset + count).replaceAll("\s+$", ""));
                offset += count;
            }
        }
        return lines;
    }
    public static ArrayList<File> pageImages(File pdf, File cache) throws IOException {
        ArrayList<File> images = new ArrayList<>();
        File directory = new File(cache, "reports");
        try (ParcelFileDescriptor fd = ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY); PdfRenderer renderer = new PdfRenderer(fd)) {
            if (renderer.getPageCount() > 20) throw new IOException("For reports over 20 pages, share the PDF instead");
            for (int i = 0; i < renderer.getPageCount(); i++) {
                try (PdfRenderer.Page page = renderer.openPage(i)) {
                    Bitmap bitmap = Bitmap.createBitmap(page.getWidth() * 2, page.getHeight() * 2, Bitmap.Config.ARGB_8888);
                    bitmap.eraseColor(Color.WHITE);
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
                    File file = new File(directory, ReportRules.id() + ".jpg");
                    try (FileOutputStream output = new FileOutputStream(file)) { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output); }
                    finally { bitmap.recycle(); }
                    images.add(file);
                }
            }
        }
        return images;
    }
}
