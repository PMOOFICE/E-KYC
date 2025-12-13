package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dao.DocumentDao;
import com.kyc.e_kyc.Dto.*;
import com.kyc.e_kyc.Entity.Document;
import com.kyc.e_kyc.enums.DocumentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;

@Service
public class DocumentService {

    @Autowired private FileStorageService fileStorageService;
    @Autowired private DocumentDao documentDao;
    @Autowired private ImageOCRService imageOCRService;
    @Autowired private PdfOCRService pdfOCRService;
    @Autowired private FaceExtractorService faceExtractorService;
    @Autowired private KycDetailsService kycDetailsService;

    public Document uploadDocument(Long userId, DocumentType docType, MultipartFile file) {

        // 1️⃣ Store file
        String filePath = fileStorageService.storeFile(
                String.valueOf(userId), docType.name(), file);
        File savedFile = new File(filePath);

        // 2️⃣ OCR extraction
        DocumentResponse extractedData = null;
        boolean isPdf = file.getOriginalFilename().toLowerCase().endsWith(".pdf");

        if (isPdf) {
            System.out.println("📄 PDF OCR not implemented yet");
        } else {
            extractedData = imageOCRService.processImage(savedFile, docType);
        }

        // 3️⃣ Face extraction
        if (!isPdf && extractedData != null) {
            String faceOutput = filePath.replace(".jpg", "_face.jpg")
                    .replace(".png", "_face.png");

            String extractedFace = faceExtractorService.extractFace(savedFile, faceOutput);
            extractedData.setPhotoUrl(extractedFace);
        }
<<<<<<< HEAD
      //  System.out.println(ext);
=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723

        // 4️⃣ Save extracted details into DB
        try {
            if (extractedData != null && extractedData.getDetails() != null) {

                switch (docType) {

                    case AADHAAR -> {
                        AadhaarDetails src = (AadhaarDetails) extractedData.getDetails();
                        AadhaarDetailsDto dto = new AadhaarDetailsDto();

                        dto.setUserId(userId);
                        dto.setExtractedName(src.getName());
                        dto.setExtractedDob(src.getDob());
                        dto.setExtractedGender(src.getGender());
<<<<<<< HEAD
                        dto.setAadhaarNumber(src.getAadhaarNumber());
                        dto.setPhotoPath(extractedData.getPhotoUrl()); // 🆕 Save Image Path
=======
                       // dto.setExtractedFatherName(src.getFatherName());
                        dto.setAadhaarNumber(src.getAadhaarNumber());
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723

                        kycDetailsService.saveOrUpdateAadhaarDetails(dto);
                    }

                    case PAN -> {
                        PanDetails src = (PanDetails) extractedData.getDetails();
                        PanDetailsDto dto = new PanDetailsDto();

                        dto.setUserId(userId);
                        dto.setExtractedName(src.getName());
                        dto.setExtractedDob(src.getDob());
<<<<<<< HEAD
                        dto.setPanNumber(src.getPanNumber());
                        dto.setExtractedFatherName(src.getFatherName());
                        dto.setPhotoPath(extractedData.getPhotoUrl()); // 🆕 Save Image Path
=======
                        dto.setExtractedFatherName(src.getFatherName());
                        dto.setPanNumber(src.getPanNumber());
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723

                        kycDetailsService.saveOrUpdatePanDetails(dto);
                    }
                }
<<<<<<< HEAD

=======
>>>>>>> df9b8c1f08825dfbc4cb4124ddca3d0982c91723
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("⚠ DB Update Failed: " + e.getMessage());
        }

        // 5️⃣ Save metadata in DB (optional)
        Document document = new Document();
        document.setUserId(userId);
        document.setDocType(docType.name());
        document.setFileName(file.getOriginalFilename());
        document.setFilePath(filePath);

        System.out.println("📌 Final Document: " + document);

        return document;
    }
}
