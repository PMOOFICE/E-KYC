package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dto.DocumentResponse;
import com.kyc.e_kyc.enums.DocumentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;

@Service
public class PdfOCRService {

    @Autowired
    private OCRSpaceClient ocrClient;

    public DocumentResponse processPDF(File file, DocumentType docType) {
        return ocrClient.callOCR(file, docType);
    }
}
