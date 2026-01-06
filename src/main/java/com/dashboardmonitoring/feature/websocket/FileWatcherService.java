package com.dashboardmonitoring.feature.websocket;

import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileWatcherService {

    private final WebSocketFileService webSocketFileService;
    private final WebSocketMessageFileService webSocketMessageFileService;

    private ScheduledExecutorService executorService;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean processing = new AtomicBoolean(false);

    private long lastModified = 0;
    private long lastFileSize = 0;
    private int previousLineCount = 0;

    @PostConstruct
    public void init() {
        try {
            File file = getFile();
            if (file != null && file.exists()) {
                lastModified = file.lastModified();
                lastFileSize = file.length();
                previousLineCount = countLines(file);
                log.info("Initial file state - Lines: {}, Size: {} bytes", previousLineCount, lastFileSize);
            }

            executorService = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "FileWatcher");
                t.setDaemon(true);
                return t;
            });

            running.set(true);

            executorService.scheduleWithFixedDelay(
                    this::checkFileChanges,
                    0,
                    1000, // Increased to 1 second to reduce frequency
                    TimeUnit.MILLISECONDS
            );

            log.info("FileWatcherService initialized successfully");

        } catch (Exception e) {
            log.error("Failed to initialize FileWatcherService", e);
        }
    }

    private void checkFileChanges() {
        if (!running.get() || processing.get()) {
            return;
        }

        processing.set(true);

        try {
            File file = getFile();

            // Handle file deletion or non-existence
            if (file == null || !file.exists()) {
                if (previousLineCount > 0) {
                    log.info("File not found or deleted - clearing all data");
                    handleFileCleared();
                }
                return;
            }

            long currentModified = file.lastModified();
            long currentFileSize = file.length();
            int currentLineCount = countLines(file);

            // Check if file was cleared (size = 0 or no lines)
            if (currentFileSize == 0 || currentLineCount == 0) {
                if (previousLineCount > 0) {
                    log.info("File was cleared - previous lines: {}, current lines: {}",
                            previousLineCount, currentLineCount);
                    handleFileCleared();
                    lastModified = currentModified;
                    lastFileSize = currentFileSize;
                    previousLineCount = 0;
                }
                return;
            }

            // Check if file was modified
            boolean fileChanged = currentModified != lastModified
                    || currentFileSize != lastFileSize
                    || currentLineCount != previousLineCount;

            if (fileChanged) {
                log.info("File change detected - Lines: {} -> {}, Size: {} -> {} bytes",
                        previousLineCount, currentLineCount, lastFileSize, currentFileSize);

                // Small delay to ensure file write is complete
                Thread.sleep(200);

                handleFileChange();

                lastModified = currentModified;
                lastFileSize = currentFileSize;
                previousLineCount = currentLineCount;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("File watcher thread interrupted");
        } catch (Exception e) {
            log.error("Error checking file changes", e);
        } finally {
            processing.set(false);
        }
    }

    private void handleFileChange() {
        try {
            webSocketMessageFileService.sendNewMessages();
        } catch (Exception e) {
            log.error("Error handling file change", e);
        }
    }

    private void handleFileCleared() {
        try {
            log.info("Handling file cleared event");
            webSocketMessageFileService.clearSentMessages();
            webSocketMessageFileService.sendNewMessages();
            previousLineCount = 0;
            lastFileSize = 0;
        } catch (Exception e) {
            log.error("Error handling file cleared", e);
        }
    }

    private int countLines(File file) {
        int lines = 0;
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
            while (reader.readLine() != null) {
                lines++;
            }
        } catch (Exception e) {
            log.error("Error counting lines", e);
        }
        return lines;
    }

    private File getFile() {
        String[] paths = {
                "src/main/resources/websocket/real-time.txt",
                "websocket/real-time.txt"
        };

        for (String path : paths) {
            File file = new File(path);
            if (file.exists()) {
                return file;
            }
        }

        return null;
    }

    @PreDestroy
    public void cleanup() {
        running.set(false);

        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        log.info("FileWatcherService cleaned up");
    }
}