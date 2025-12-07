package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dto.DocumentResponse;
import com.kyc.e_kyc.enums.DocumentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.util.Objects;

@Service
public class ImageOCRService {

    @Autowired
    private OCRSpaceClient ocrClient;

    @Autowired
    private FaceExtractorService faceExtractorService;

    public DocumentResponse processImage(File file, DocumentType docType) {

        DocumentResponse response = ocrClient.callOCR(file, docType);

        String faceOutput = file.getParent() + "/face_" + System.currentTimeMillis() + ".jpg";
        String facePath = faceExtractorService.extractFace(file, faceOutput);

        response.setPhotoUrl(Objects.requireNonNullElse(facePath, "NO_FACE_FOUND"));

//        if (facePath != null) {
//            response.setPhotoUrl(facePath);
//        } else {
//            response.setPhotoUrl("NO_FACE_FOUND");
//        }


        return response;
    }
}
