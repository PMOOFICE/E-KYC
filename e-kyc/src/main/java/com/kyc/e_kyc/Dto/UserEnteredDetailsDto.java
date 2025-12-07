package com.kyc.e_kyc.Dto;

import lombok.Data;

@Data
public class UserEnteredDetailsDto {
    private Long id;
    private Long userId;
    private String fullName;
    private String dob;
    private String gender;
    private String fatherName;
    private String aadhaarNumber;
    private String panNumber;
}
