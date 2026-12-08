
package com.campusconnect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    private FileStorageService service;

    @BeforeEach
    void setUp() {
        service = new FileStorageService(tempDir.toString());
    }

    @Test
    void storeValidPdfSuccessfully() throws Exception {

        byte[] pdfContent = "%PDF-test content".getBytes();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                pdfContent
        );

        String storedPath = service.storeFile(file);

        Path savedFile = Path.of(storedPath);

        assertTrue(Files.exists(savedFile));
        assertTrue(savedFile.getFileName().toString().endsWith(".pdf"));
        assertArrayEquals(pdfContent, Files.readAllBytes(savedFile));
    }

    @Test
    void rejectEmptyFile() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.storeFile(file)
        );
    }

    @Test
    void rejectFileLargerThan5MB() {

        byte[] largeContent = new byte[5 * 1024 * 1024 + 1];

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.pdf",
                "application/pdf",
                largeContent
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.storeFile(file)
        );

        assertEquals(
                "File size cannot exceed 5 MB",
                exception.getMessage()
        );
    }

    @Test
    void rejectUnsupportedFileType() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.txt",
                "text/plain",
                "some text".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.storeFile(file)
        );
    }

    @Test
    void rejectFileWithIncorrectContentSignature() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "fake.pdf",
                "application/pdf",
                "This is not a PDF".getBytes()
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.storeFile(file)
        );

        assertEquals(
                "File content does not match an allowed file type",
                exception.getMessage()
        );
    }

    @Test
    void loadExistingFileSuccessfully() throws Exception {

        Path existingFile = tempDir.resolve("document.pdf");

        Files.write(existingFile, "%PDF-test".getBytes());

        Path result = service.loadFile("document.pdf");

        assertEquals(existingFile, result);
        assertTrue(Files.exists(result));
    }

    @Test
    void rejectLoadingNonexistentFile() {

        assertThrows(
                RuntimeException.class,
                () -> service.loadFile("missing.pdf")
        );
    }

    @Test
    void rejectLoadingFileOutsideStorageDirectory() {

        assertThrows(
                RuntimeException.class,
                () -> service.loadFile("../secret.pdf")
        );
    }

    @Test
    void deleteStoredFileSuccessfully() throws Exception {

        Path file = tempDir.resolve("document.pdf");

        Files.write(file, "%PDF-test".getBytes());

        assertTrue(Files.exists(file));

        service.deleteFile(file.toString());

        assertFalse(Files.exists(file));
    }
}
