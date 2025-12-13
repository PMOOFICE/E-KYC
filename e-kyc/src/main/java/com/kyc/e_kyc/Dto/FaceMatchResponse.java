package com.kyc.e_kyc.Dto;
import lombok.Data;

@Data
public class FaceMatchResponse {
    private boolean matched;
    private double score;
    private String message;
}
