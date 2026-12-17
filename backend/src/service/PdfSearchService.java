package service;

import java.io.File;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/** Searches inside PDFs. Extracted text is cached so repeat searches are fast. */
public class PdfSearchService {

    private static final long MAX_PDF_BYTES = 25L * 1024 * 1024; // skip huge PDFs
    private static final int MAX_PAGES = 150;                    // only read the first pages
    private static final long MAX_CACHE_CHARS = 30_000_000L;     // ~60 MB of cached text

    private static final class Entry {
        final long modified;
        final long size;
        final String text;

        Entry(long modified, long size, String text) {
            this.modified = modified;
            this.size = size;
            this.text = text;
        }
    }

    private final Map<String, Entry> cache = new ConcurrentHashMap<>();
    private final AtomicLong cachedChars = new AtomicLong();

    public PdfSearchService() {
        // PDFBox is chatty about fonts; keep the console clean.
        Logger.getLogger("org.apache.pdfbox").setLevel(Level.OFF);
        Logger.getLogger("org.apache.fontbox").setLevel(Level.OFF);
    }

    public static boolean isPdf(String fileName) {
        return fileName.toLowerCase(Locale.ROOT).endsWith(".pdf");
    }

    public static boolean isReadable(File file) {
        return file.isFile() && file.length() > 0 && file.length() <= MAX_PDF_BYTES;
    }

    /** True if every search term appears in the PDF text. */
    public boolean containsAll(File file, String[] terms) {
        String text = textOf(file);
        if (text == null) {
            return false;
        }
        for (String term : terms) {
            if (!text.contains(term)) {
                return false;
            }
        }
        return true;
    }

    private String textOf(File file) {
        String key = file.getAbsolutePath();
        long modified = file.lastModified();
        long size = file.length();

        Entry cached = cache.get(key);
        if (cached != null && cached.modified == modified && cached.size == size) {
            return cached.text;
        }

        String text;
        try (PDDocument document = Loader.loadPDF(file)) {
            if (document.isEncrypted()) {
                text = "";
            } else {
                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setEndPage(MAX_PAGES);
                text = stripper.getText(document).toLowerCase(Locale.ROOT);
            }
        } catch (Exception | OutOfMemoryError e) {
            text = ""; // corrupt / unreadable PDF: treat as "no match"
        }

        if (cachedChars.get() + text.length() <= MAX_CACHE_CHARS) {
            cache.put(key, new Entry(modified, size, text));
            cachedChars.addAndGet(text.length());
        }
        return text;
    }
}
