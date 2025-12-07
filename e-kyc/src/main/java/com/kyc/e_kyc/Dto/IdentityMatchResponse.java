package com.kyc.e_kyc.Dto;

import lombok.Data;

@Data
public class IdentityMatchResponse {
    private boolean nameMatch;
    private boolean dobMatch;
    private boolean fatherMatch;
    private boolean aadhaarMatch;
    private boolean panMatch;
    private double faceMatchedPercentage;
    private boolean fullyVerified;

    private String message;
}
