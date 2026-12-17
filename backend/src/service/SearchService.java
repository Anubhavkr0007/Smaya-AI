package service;

import Model.SearchOutcome;
import Model.SearchResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Searches file names (fast) and PDF contents (slower) under the search root.
 * Heavy/system folders are skipped and every search has a time limit,
 * so a search can never hang the app.
 */
public class SearchService {

    private static final int MAX_RESULTS = 100;
    private static final int MAX_DEPTH = 10;
    private static final long WALK_BUDGET_MS = 8_000;
    private static final long TOTAL_BUDGET_MS = 25_000;

    private static final Set<String> SKIP_DIRS = Set.of(
            "node_modules", "appdata", "library", "$recycle.bin", "system volume information",
            "windows", "program files", "program files (x86)", "programdata",
            "__pycache__", "venv", "site-packages", "target", "build", "dist", "out", "bin", "obj");

    private final PdfSearchService pdfSearchService = new PdfSearchService();

    public static Path searchRoot() {
        String custom = System.getenv("SMAYA_ROOT");
        Path root = Path.of(custom != null && !custom.isBlank() ? custom : System.getProperty("user.home"));
        try {
            return root.toRealPath();
        } catch (IOException e) {
            return root.toAbsolutePath().normalize();
        }
    }

    public SearchOutcome search(String keyword) {
        long start = System.currentTimeMillis();
        List<SearchResult> results = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            return new SearchOutcome(results, false, 0);
        }

        String[] terms = keyword.trim().toLowerCase(Locale.ROOT).split("\\s+");
        Path root = searchRoot();
        if (!Files.isDirectory(root)) {
            return new SearchOutcome(results, false, 0);
        }

        List<File> pdfCandidates = new ArrayList<>();
        boolean[] partial = {false};
        long walkDeadline = start + WALK_BUDGET_MS;

        try {
            Files.walkFileTree(root, EnumSet.noneOf(FileVisitOption.class), MAX_DEPTH,
                    new SimpleFileVisitor<Path>() {
                        @Override
                        public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                            if (dir.equals(root)) {
                                return FileVisitResult.CONTINUE;
                            }
                            String name = dir.getFileName() == null ? "" : dir.getFileName().toString();
                            if (name.startsWith(".") || SKIP_DIRS.contains(name.toLowerCase(Locale.ROOT))) {
                                return FileVisitResult.SKIP_SUBTREE;
                            }
                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                            if (System.currentTimeMillis() > walkDeadline) {
                                partial[0] = true;
                                return FileVisitResult.TERMINATE;
                            }
                            String fileName = file.getFileName().toString();
                            String lower = fileName.toLowerCase(Locale.ROOT);

                            if (containsAll(lower, terms)) {
                                results.add(toResult(file, "name"));
                                if (results.size() >= MAX_RESULTS) {
                                    partial[0] = true;
                                    return FileVisitResult.TERMINATE;
                                }
                            } else if (PdfSearchService.isPdf(fileName)) {
                                File f = file.toFile();
                                if (PdfSearchService.isReadable(f)) {
                                    pdfCandidates.add(f);
                                }
                            }
                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFileFailed(Path file, IOException exc) {
                            return FileVisitResult.CONTINUE; // locked / no permission: ignore
                        }
                    });
        } catch (IOException e) {
            // keep whatever was found
        }

        results.sort(byName());

        // Phase 2: look inside PDFs (in parallel, within the time budget).
        if (results.size() < MAX_RESULTS && !pdfCandidates.isEmpty()) {
            List<SearchResult> contentHits = scanPdfs(pdfCandidates, terms, start + TOTAL_BUDGET_MS,
                    MAX_RESULTS - results.size(), partial);
            contentHits.sort(byName());
            results.addAll(contentHits);
        }

        return new SearchOutcome(results, partial[0], System.currentTimeMillis() - start);
    }

    private List<SearchResult> scanPdfs(List<File> pdfs, String[] terms, long deadline, int limit,
                                        boolean[] partial) {
        int threads = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
        ExecutorService pool = Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r, "pdf-scan");
            t.setDaemon(true);
            return t;
        });

        List<Future<SearchResult>> futures = new ArrayList<>();
        for (File pdf : pdfs) {
            futures.add(pool.submit(() ->
                    pdfSearchService.containsAll(pdf, terms) ? toResult(pdf.toPath(), "content") : null));
        }

        List<SearchResult> hits = new ArrayList<>();
        try {
            for (Future<SearchResult> future : futures) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0 || hits.size() >= limit) {
                    partial[0] = true;
                    break;
                }
                try {
                    SearchResult hit = future.get(remaining, TimeUnit.MILLISECONDS);
                    if (hit != null) {
                        hits.add(hit);
                    }
                } catch (java.util.concurrent.TimeoutException e) {
                    partial[0] = true;
                    break;
                } catch (java.util.concurrent.ExecutionException e) {
                    // one bad PDF must not break the search
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdownNow();
        }
        return hits;
    }

    private static boolean containsAll(String text, String[] terms) {
        for (String term : terms) {
            if (!text.contains(term)) {
                return false;
            }
        }
        return true;
    }

    private static Comparator<SearchResult> byName() {
        return Comparator.comparing(SearchResult::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(SearchResult::getPath, String.CASE_INSENSITIVE_ORDER);
    }

    private static SearchResult toResult(Path file, String matchedBy) {
        return new SearchResult(file.getFileName().toString(),
                file.toAbsolutePath().normalize().toString(), extension(file), matchedBy);
    }

    private static String extension(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) {
            return "Unknown";
        }
        return name.substring(dot + 1).toUpperCase(Locale.ROOT);
    }
}
