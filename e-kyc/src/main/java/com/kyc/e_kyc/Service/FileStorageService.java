package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.config.FileStorageConfig;
import com.kyc.e_kyc.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    @Autowired
    public FileStorageService(FileStorageConfig config) {
        this.fileStorageLocation = Paths.get(config.getUploadDir())
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new FileStorageException("❌ Could not create upload directory", ex);
        }
    }

    /**
     * Store permanent document in folder:
     * uploads/{userId}/{docType}/timestamp_filename.ext
     */
    public String storeFile(String userId, String docType, MultipartFile file) {
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            if (originalFilename.contains("..")) {
                throw new FileStorageException("❌ Invalid file path sequence: " + originalFilename);
            }

            Path userDir = this.fileStorageLocation.resolve(userId).resolve(docType.toLowerCase());
            Files.createDirectories(userDir);

            String filename = System.currentTimeMillis() + "_" + originalFilename;
            Path target = userDir.resolve(filename);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();

        } catch (IOException ex) {
            throw new FileStorageException("❌ Could not store file: " + originalFilename, ex);
        }
    }


    /**
     * Save temporary OCR processing file:
     * uploads/temp/timestamp_filename.ext
     */
    public File saveTempFile(MultipartFile file) {
        try {
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String filename = System.currentTimeMillis() + "_" + originalFilename;

            Path tempDir = this.fileStorageLocation.resolve("temp");
            Files.createDirectories(tempDir);

            Path tempFilePath = tempDir.resolve(filename);
            Files.copy(file.getInputStream(), tempFilePath, StandardCopyOption.REPLACE_EXISTING);

            return tempFilePath.toFile();

        } catch (IOException ex) {
            throw new FileStorageException("❌ Failed to create temporary file", ex);
        }
    }
}
