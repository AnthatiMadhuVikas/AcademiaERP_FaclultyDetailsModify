package com.example.erp.service;

import com.example.erp.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

/** Photographs live on disk; the database stores only the relative path (never a blob). */
@Service
public class FileStorageService {
    private static final Path DIR = Paths.get("uploads");

    /** Returns the stored path, or null when no file was uploaded. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(8);
            boolean jpg = head.length >= 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF;
            boolean png = head.length >= 4 && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G';
            if (!jpg && !png) throw new BusinessException("Photograph must be a real .jpg or .png image.");
            String name = UUID.randomUUID() + (jpg ? ".jpg" : ".png");   // extension from CONTENT, name from UUID
            Files.createDirectories(DIR);
            try (InputStream again = file.getInputStream()) {
                Files.copy(again, DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            return "uploads/" + name;
        } catch (IOException e) {
            throw new BusinessException("Could not store the photograph, please try again.");
        }
    }

    /** Best-effort delete; only ever touches files directly inside uploads/. */
    public void delete(String path) {
        if (path == null) return;
        try { Files.deleteIfExists(DIR.resolve(Paths.get(path).getFileName())); }
        catch (IOException | RuntimeException ignored) { }
    }
}
