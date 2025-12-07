package com.kyc.e_kyc.Controller;

import com.kyc.e_kyc.Dto.FaceMatchResponse;
import com.kyc.e_kyc.Dto.UserEnteredDetailsDto;
import com.kyc.e_kyc.Entity.Document;
import com.kyc.e_kyc.Service.DocumentService;
import com.kyc.e_kyc.Service.FaceMatchingService;
import com.kyc.e_kyc.Service.KycDetailsService;
import com.kyc.e_kyc.Service.KycMatchingService;
import com.kyc.e_kyc.config.JwtUtil;
import com.kyc.e_kyc.enums.DocumentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired private DocumentService documentService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private KycDetailsService kycDetailsService;
    @Autowired private FaceMatchingService faceMatchingService;
    @Autowired private KycMatchingService identityService;


    // =====================================================
    // 📌 1️⃣ DOCUMENT UPLOAD (Aadhaar / PAN)
    // =====================================================
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType,
            @RequestHeader(name = "Authorization", required = false) String token
    ) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("❌ Missing / Invalid Authorization Token");
            }
            String jwt = token.substring(7);
            Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

            DocumentType docType;
            try {
                docType = DocumentType.valueOf(documentType.toUpperCase());
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("❌ Invalid documentType! Allowed: AADHAAR, PAN");
            }

            Document response = documentService.uploadDocument(userId, docType, file);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("❌ Server Error: " + e.getMessage());
        }
    }

    // =====================================================
    // 📌 2️⃣ USER ENTERED DETAILS (Manual form)
    // =====================================================
    @PostMapping("/user-details")
    public ResponseEntity<?> saveUserDetails(@RequestBody UserEnteredDetailsDto dto) {
        kycDetailsService.saveOrUpdateUserEnteredDetails(dto);
        return ResponseEntity.ok("User details saved successfully");
    }

    @GetMapping("/user-details")
    public ResponseEntity<?> getUserDetails() {
        return kycDetailsService.getUserEnteredDetails()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =====================================================
    // 📌 3️⃣ GET Aadhaar Extracted Details
    // =====================================================
    @GetMapping("/aadhaar")
    public ResponseEntity<?> getAadhaarDetails(@RequestHeader("Authorization") String token) {
        return kycDetailsService.getAadhaarDetails()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =====================================================
    // 📌 4️⃣ GET PAN Extracted Details
    // =====================================================
    @GetMapping("/pan")
    public ResponseEntity<?> getPanDetails(@RequestHeader("Authorization") String token) {
        return kycDetailsService.getPanDetails()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =====================================================
    // ⭐ NEW → FACE MATCH API
    // =====================================================
    @GetMapping("/face-match")
    public ResponseEntity<FaceMatchResponse> verifyFace(@RequestHeader("Authorization") String token) {

        // 🔐 Token validation already handled by JWT filter
        FaceMatchResponse result = faceMatchingService.matchFaces();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/match-identity")
    public ResponseEntity<?> matchIdentity(
            @RequestHeader("Authorization") String token
    ) {
        String jwt = token.substring(7);
        Long userId = Long.valueOf(jwtUtil.extractUserId(jwt));

        return ResponseEntity.ok(identityService.matchIdentity());
    }

    // ===== TEST API =====
    @GetMapping("/test")
    public String testAPI() {
        return "Document Upload API is running ✔";
    }
}
