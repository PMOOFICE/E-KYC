package com.kyc.e_kyc.Entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {

    private String userId;        // UUID
    private String name;
    private String email;
    private String password;
    private String role;
}
