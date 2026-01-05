package com.sms.automation.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Simple helpers to wait for downloaded files.
 *
 * Why this exists:
 * - The application may generate dynamic filenames (Vietnamese, spaces, timestamps...)
 * - Different environments may produce slightly different names
 *
 * So tests should prefer waiting for "any new .xlsx/.pdf" instead of strict names.
 */
public class DownloadUtils {

    public static void clearDirectory(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (var stream = Files.list(dir)) {
            stream.forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        }
    }

    /**
     * Returns the newest file in directory matching regex.
     */
    public static Optional<Path> newestFile(Path dir, Pattern namePattern) throws IOException {
        if (!Files.exists(dir)) return Optional.empty();
        try (var stream = Files.list(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> namePattern.matcher(p.getFileName().toString()).matches())
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified()));
        }
    }

    /**
     * Backward-compatible: wait for file matching regex.
     */
    public static Path waitForFile(Path dir, Pattern namePattern, Duration timeout) throws Exception {
        return waitForAnyFile(dir, timeout, namePattern, null);
    }

    /**
     * Preferred: wait for ANY downloaded file with the given extensions.
     *
     * Example: waitForAnyByExtension(downloadDir, 60s, "xlsx")
     */
    public static Path waitForAnyByExtension(Path dir, Duration timeout, String... extensions) throws Exception {
        Set<String> extSet = Arrays.stream(extensions)
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.toLowerCase(Locale.ROOT).replaceFirst("^\\.", ""))
                .collect(Collectors.toSet());

        return waitForAnyFile(dir, timeout, null, extSet);
    }

    private static Path waitForAnyFile(Path dir, Duration timeout, Pattern namePattern, Set<String> extensions) throws Exception {
        Instant end = Instant.now().plus(timeout);

        while (Instant.now().isBefore(end)) {
            if (Files.exists(dir)) {
                try (var stream = Files.list(dir)) {
                    Optional<Path> newest = stream
                            .filter(Files::isRegularFile)
                            .filter(p -> {
                                String fn = p.getFileName().toString();
                                // ignore Chrome temp
                                if (fn.endsWith(".crdownload")) return false;

                                if (namePattern != null && !namePattern.matcher(fn).matches()) return false;

                                if (extensions != null && !extensions.isEmpty()) {
                                    int dot = fn.lastIndexOf('.');
                                    if (dot < 0) return false;
                                    String ext = fn.substring(dot + 1).toLowerCase(Locale.ROOT);
                                    return extensions.contains(ext);
                                }
                                return true;
                            })
                            .max(Comparator.comparingLong(p -> p.toFile().lastModified()));

                    if (newest.isPresent()) {
                        Path file = newest.get();
                        // Ensure file has content (not 0 bytes while still writing)
                        if (Files.size(file) > 0) {
                            return file;
                        }
                    }
                }
            }

            Thread.sleep(300);
        }

        // Debug support: list directory contents when timeout
        String debug = "";
        try {
            if (Files.exists(dir)) {
                try (var stream = Files.list(dir)) {
                    List<String> files = stream
                            .map(p -> p.getFileName().toString())
                            .sorted()
                            .collect(Collectors.toList());
                    debug = " Existing files=" + files;
                }
            } else {
                debug = " (download directory does not exist)";
            }
        } catch (Exception ignored) {
        }

        String criteria;
        if (namePattern != null) {
            criteria = "matching: " + namePattern;
        } else if (extensions != null && !extensions.isEmpty()) {
            criteria = "with extensions: " + extensions;
        } else {
            criteria = "any file";
        }

        throw new TimeoutException("Timeout waiting for download (" + criteria + ") in: " + dir + debug);
    }

    public static class TimeoutException extends RuntimeException {
        public TimeoutException(String msg) {
            super(msg);
        }
    }
}
