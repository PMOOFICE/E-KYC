package com.kyc.e_kyc.Dto;

import lombok.Data;

@Data
public class AadhaarDetailsDto {
    private Long id;
    private Long userId;
    private String extractedName;
    private String extractedDob;
    private String extractedGender;
    private String extractedFatherName;
    private String aadhaarNumber;
    private String photoPath;
}
