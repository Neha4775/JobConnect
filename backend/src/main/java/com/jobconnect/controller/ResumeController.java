package com.jobconnect.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    @Value("${app.upload.dir:uploads/resumes}")
    private String uploadDir;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please select a PDF."));
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Maximum file size is 5 MB."));
            }

            byte[] content = file.getBytes();

            if (content.length < 5 ||
                !new String(content, 0, 5,
                    java.nio.charset.StandardCharsets.US_ASCII)
                    .equals("%PDF-")) {

                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Only valid PDF files are allowed."));
            }

            Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directory);

            String filename = UUID.randomUUID() + ".pdf";
            Path destination = directory.resolve(filename).normalize();

            if (!destination.startsWith(directory)) {
                return ResponseEntity.badRequest().build();
            }

            Files.write(destination, content);

            return ResponseEntity.ok(Map.of(
                "message", "Resume uploaded successfully",
                "resumePath", "/api/resumes/" + filename
            ));

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("message", "Resume upload failed."));
        }
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> viewResume(
            @PathVariable String filename) {

        if (!filename.matches(
                "[0-9a-fA-F-]{36}\\.pdf")) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path file = directory.resolve(filename).normalize();

            if (!file.startsWith(directory) || !Files.isRegularFile(file)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"" + filename + "\"")
                .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}