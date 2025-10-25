package com.recruitment.system.service;

import jakarta.annotation.PostConstruct;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final List<String> ALLOWED_EXTENSIONS = Arrays.asList("pdf", "docx");

    private Path rootLocation;

    @PostConstruct
    public void init() {
        try {
            rootLocation = Paths.get(uploadDir);
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    public String store(MultipartFile file, String userId) {

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new RuntimeException("File has no name.");
        }

        String cleanFilename = StringUtils.cleanPath(originalFilename);
        cleanFilename = Paths.get(cleanFilename).getFileName().toString();

        String extension = FilenameUtils.getExtension(cleanFilename);

        if (extension != null && !extension.isEmpty()) {
            extension = extension.replaceAll("[^a-zA-Z0-9]", "");
        }

        if (extension == null || extension.isEmpty() || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new RuntimeException("Invalid file type. Only PDF and DOCX are allowed.");
        }

        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Failed to store empty file.");
            }

            Path userDir = rootLocation.resolve(userId);
            Files.createDirectories(userDir);

            String filename = "resume." + extension.toLowerCase();
            Path destinationFile = userDir.resolve(filename)
                    .normalize().toAbsolutePath();

            // We can remove the debug lines now

            // --- HERE IS THE FIX ---
            // We must normalize userDir's path to match the normalized destinationFile's parent path.
            if (!destinationFile.getParent().equals(userDir.toAbsolutePath().normalize())) {
                // --- END OF FIX ---

                // This error should be impossible now.
                throw new RuntimeException("Cannot store file outside current directory. Path comparison failed.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return destinationFile.toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file.", e);
        }
    }
}