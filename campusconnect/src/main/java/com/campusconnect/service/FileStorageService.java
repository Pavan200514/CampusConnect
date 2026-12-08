
package com.campusconnect.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@Service
public class FileStorageService {

    private final Path storageLocation;

    public FileStorageService(
            @Value("${file.upload-dir}") String uploadDir) {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(storageLocation);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not create upload directory", e);
        }
    }

    public String storeFile(MultipartFile file) {
        validateFile(file);

        String originalFileName = file.getOriginalFilename();

        String extension = "";

        if (originalFileName != null &&
                originalFileName.contains(".")) {
            extension = originalFileName.substring(
                    originalFileName.lastIndexOf("."));
        }

        String storedFileName =
                UUID.randomUUID() + extension;

        try {
            Path targetLocation =
                    storageLocation.resolve(storedFileName)
                            .normalize();

            if (!targetLocation.startsWith(storageLocation)) {
                throw new RuntimeException("Invalid file path");
            }

            Files.copy(
                    file.getInputStream(),
                    targetLocation,
                    StandardCopyOption.REPLACE_EXISTING);

            return targetLocation.toString();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not store file", e);
        }
    }
    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("application/pdf") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/png"))) {

            throw new IllegalArgumentException(
                    "Only PDF, JPG and PNG files are allowed");
        }
        try {
            byte[] fileBytes = file.getBytes();

            boolean isPdf =
                    fileBytes.length >= 5 &&
                            new String(fileBytes, 0, 5)
                                    .equals("%PDF-");

            boolean isPng =
                    fileBytes.length >= 8 &&
                            fileBytes[0] == (byte) 0x89 &&
                            fileBytes[1] == 0x50 &&
                            fileBytes[2] == 0x4E &&
                            fileBytes[3] == 0x47;

            boolean isJpeg =
                    fileBytes.length >= 3 &&
                            fileBytes[0] == (byte) 0xFF &&
                            fileBytes[1] == (byte) 0xD8 &&
                            fileBytes[2] == (byte) 0xFF;

            if (!isPdf && !isPng && !isJpeg) {
                throw new IllegalArgumentException(
                        "File content does not match an allowed file type");
            }

        } catch (IOException e) {
            throw new RuntimeException("Unable to validate file", e);
        }

    }
    public Path loadFile(String fileName) {

        Path filePath = storageLocation.resolve(fileName)
                .normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new RuntimeException("Invalid file path");
        }

        if (!Files.exists(filePath)) {
            throw new RuntimeException("File not found");
        }

        return filePath;
    }
    public void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to delete stored file", e);
        }
    }
}

