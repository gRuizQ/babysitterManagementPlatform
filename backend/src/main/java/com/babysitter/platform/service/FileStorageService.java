package com.babysitter.platform.service;

import com.babysitter.platform.exception.ApiExceptions.BusinessException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    @Value("${app.uploads.root:uploads}")
    private String uploadsRoot;

    public String upload(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File is required");
        }
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        String filename = UUID.randomUUID() + "-" + originalFilename.replace("..", "");
        Path destination = Paths.get(uploadsRoot, folder).normalize();
        try {
            Files.createDirectories(destination);
            Files.copy(file.getInputStream(), destination.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("Failed to store file: " + ex.getMessage());
        }
        return "/uploads/" + folder + "/" + filename;
    }
}
