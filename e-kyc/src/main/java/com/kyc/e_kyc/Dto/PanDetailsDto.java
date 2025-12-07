package com.kyc.e_kyc.Dto;

import lombok.Data;

@Data
public class PanDetailsDto {
    private Long id;
    private Long userId;
    private String extractedName;
    private String extractedFatherName;
    private String panNumber;
    private String extractedDob;
    private String photoPath;
}
