package com.kyc.e_kyc.Dto;

import com.kyc.e_kyc.enums.DocumentType;
import lombok.Data;

@Data
public class DocumentResponse {
    private DocumentType documentType;
    private Object details; // Can be AadhaarDetails or PanDetails
    private String photoUrl;
    private String message;
    private String filePath;


}
