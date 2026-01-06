package com.dashboardmonitoring.feature.websocket;

import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class WebSocketFileServiceImpl implements WebSocketFileService {

    private static final String CLASSPATH_FILE = "websocket/real-time.txt";
    private static final String DELIMITER = "\\]\\=\\[";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public List<ErrorTableResponse> getMessageRealTime() {
        return readNotificationsFromFile();
    }

    @Override
    public List<ErrorTableResponse> getNewMessageRealTime() {
        // This method should not track sent messages - let WebSocketMessageFileService handle that
        return readNotificationsFromFile();
    }

    @Override
    public Long countMessageUnread() {
        return (long) readNotificationsFromFile().size();
    }

    private List<ErrorTableResponse> readNotificationsFromFile() {
        List<ErrorTableResponse> notifications = new ArrayList<>();

        try (BufferedReader reader = getFileReader()) {
            if (reader == null) {
                return notifications;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    notifications.add(parseLine(line));
                } catch (Exception ignored) {
                }
            }

        } catch (IOException ignored) {
        }

        return notifications;
    }

    private BufferedReader getFileReader() {
        String[] paths = {
                "src/main/resources/websocket/real-time.txt",
                "websocket/real-time.txt"
        };

        for (String path : paths) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    return new BufferedReader(new FileReader(file));
                }
            } catch (Exception ignored) {
            }
        }

        try {
            ClassPathResource resource = new ClassPathResource(CLASSPATH_FILE);
            if (resource.exists()) {
                return new BufferedReader(new InputStreamReader(resource.getInputStream()));
            }
        } catch (Exception ignored) {
        }

        return null;
    }

    private ErrorTableResponse parseLine(String line) {
        String[] parts = line.split(DELIMITER);

        if (parts.length < 7) {
            throw new IllegalArgumentException("Invalid format");
        }

        String id = parts[0].replaceAll("^\\[?", "");

        return ErrorTableResponse.builder()
                .no(Long.parseLong(id.trim()))
                .schemaName(parts[1].trim())
                .tableName(parts[2].trim())
                .errorMessage(parts[3].trim())
                .errorTime(String.valueOf(LocalDateTime.parse(parts[4].trim(), DATE_FORMATTER)))
                .build();
    }
}